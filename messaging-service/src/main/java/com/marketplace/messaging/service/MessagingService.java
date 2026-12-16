package com.marketplace.messaging.service;

import com.marketplace.common.event.MessageSentEvent;
import com.marketplace.common.exception.ForbiddenException;
import com.marketplace.common.exception.ResourceNotFoundException;
import com.marketplace.messaging.dto.ConversationDto;
import com.marketplace.messaging.dto.CreateConversationRequest;
import com.marketplace.messaging.dto.MessageDto;
import com.marketplace.messaging.dto.SendMessageRequest;
import com.marketplace.messaging.entity.Conversation;
import com.marketplace.messaging.entity.Message;
import com.marketplace.messaging.repository.ConversationRepository;
import com.marketplace.messaging.repository.MessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Conversation and message lifecycle, with strict participant isolation:
 * a caller may only read from or write to a conversation they take part in,
 * either as its customer or as staff of its store.
 */
@Service
@RequiredArgsConstructor
public class MessagingService {

    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;
    private final MessageEventPublisher eventPublisher;
    private final MessageBroadcaster broadcaster;

    /**
     * Customer-facing: open (or resume) a conversation with a store. One
     * conversation exists per (customer, store, order) triple, so repeated
     * calls resume the existing thread instead of forking a new one.
     */
    @Transactional
    public ConversationDto createConversation(UUID customerId, UUID storeId, CreateConversationRequest request) {
        UUID orderId = request == null ? null : request.getOrderId();
        String subject = request == null || request.getSubject() == null ? null : request.getSubject();

        if (orderId != null) {
            return conversationRepository
                    .findByCustomerIdAndStoreIdAndOrderId(customerId, storeId, orderId)
                    .map(existing -> toDto(existing, unreadCountFor(existing, customerId)))
                    .orElseGet(() -> toDto(createNewConversation(customerId, storeId, orderId, subject), 0));
        }

        // No order: resume the customer's general thread with this store if one exists.
        List<Conversation> existing = conversationRepository.findByCustomerId(customerId);
        return existing.stream()
                .filter(c -> c.getStoreId().equals(storeId) && c.getOrderId() == null)
                .findFirst()
                .map(c -> toDto(c, unreadCountFor(c, customerId)))
                .orElseGet(() -> toDto(createNewConversation(customerId, storeId, null, subject), 0));
    }

    private Conversation createNewConversation(UUID customerId, UUID storeId, UUID orderId, String subject) {
        Conversation conversation = Conversation.builder()
                .customerId(customerId)
                .storeId(storeId)
                .orderId(orderId)
                .subject(subject)
                .build();
        return conversationRepository.save(conversation);
    }

    @Transactional(readOnly = true)
    public List<ConversationDto> listCustomerConversations(UUID customerId) {
        return conversationRepository.findByCustomerId(customerId).stream()
                .map(c -> toDto(c, unreadCountFor(c, customerId)))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ConversationDto> listStoreConversations(UUID storeId) {
        return conversationRepository.findByStoreId(storeId).stream()
                .map(c -> toDto(c, unreadCountFor(c, storeId)))
                .toList();
    }

    /**
     * Send a message. {@code asCustomer} selects which side of the
     * conversation the caller represents; the other side is resolved from
     * the conversation itself, which keeps a customer from impersonating a
     * store and a store from impersonating a customer.
     */
    @Transactional
    public MessageDto sendMessage(UUID callerId, UUID callerStoreId, boolean asCustomer, SendMessageRequest request) {
        Conversation conversation = conversationRepository.findById(request.getConversationId())
                .orElseThrow(() -> new ResourceNotFoundException("Conversation", request.getConversationId().toString()));

        UUID senderId;
        String senderType;
        UUID receiverId;
        if (asCustomer) {
            if (!conversation.getCustomerId().equals(callerId)) {
                throw new ForbiddenException("You are not a participant of this conversation");
            }
            senderId = callerId;
            senderType = "CUSTOMER";
            receiverId = conversation.getStoreId();
        } else {
            if (callerStoreId == null || !conversation.getStoreId().equals(callerStoreId)) {
                throw new ForbiddenException("You do not manage this store's conversations");
            }
            senderId = callerStoreId;
            senderType = "SELLER";
            receiverId = conversation.getCustomerId();
        }

        Message message = Message.builder()
                .conversationId(conversation.getId())
                .senderId(senderId)
                .senderType(senderType)
                .content(request.getContent().trim())
                .isRead(false)
                .build();
        message = messageRepository.save(message);
        conversationRepository.save(conversation); // bump updatedAt

        MessageDto dto = toMessageDto(message);
        broadcaster.broadcast(dto, senderType, message.getContent());
        eventPublisher.publishMessageSent(MessageSentEvent.builder()
                .messageId(message.getId())
                .conversationId(conversation.getId())
                .senderId(senderId)
                .receiverId(receiverId)
                .orderId(conversation.getOrderId())
                .storeId(conversation.getStoreId())
                .summary(summaryOf(message.getContent()))
                .occurredAt(message.getCreatedAt())
                .build());
        return dto;
    }

    @Transactional(readOnly = true)
    public List<MessageDto> getConversationMessages(UUID callerId, UUID callerStoreId, boolean asCustomer, UUID conversationId) {
        requireParticipation(callerId, callerStoreId, asCustomer, conversationId);
        return messageRepository.findByConversationIdOrderByCreatedAtAsc(conversationId).stream()
                .map(this::toMessageDto)
                .toList();
    }

    /** Mark every message the other side sent as read (from the caller's perspective). */
    @Transactional
    public void markConversationRead(UUID callerId, UUID callerStoreId, boolean asCustomer, UUID conversationId) {
        Conversation conversation = requireParticipation(callerId, callerStoreId, asCustomer, conversationId);
        UUID readerId = asCustomer ? callerId : callerStoreId;
        List<Message> unread = messageRepository.findByConversationIdAndSenderIdNotAndIsReadFalse(conversationId, readerId);
        unread.forEach(m -> m.setIsRead(true));
        if (!unread.isEmpty()) {
            messageRepository.saveAll(unread);
            conversationRepository.save(conversation);
        }
    }

    private int unreadCountFor(Conversation c, UUID readerId) {
        return messageRepository.countByConversationIdAndSenderIdNotAndIsReadFalse(c.getId(), readerId);
    }

    private Conversation requireParticipation(UUID callerId, UUID callerStoreId, boolean asCustomer, UUID conversationId) {
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new ResourceNotFoundException("Conversation", conversationId.toString()));
        if (asCustomer) {
            if (!conversation.getCustomerId().equals(callerId)) {
                throw new ForbiddenException("You are not a participant of this conversation");
            }
        } else {
            if (callerStoreId == null || !conversation.getStoreId().equals(callerStoreId)) {
                throw new ForbiddenException("You do not manage this store's conversations");
            }
        }
        return conversation;
    }

    private String summaryOf(String content) {
        String oneLine = content.replaceAll("\\s+", " ").trim();
        return oneLine.length() > 160 ? oneLine.substring(0, 160) + "…" : oneLine;
    }

    private ConversationDto toDto(Conversation c, int unreadCount) {
        return ConversationDto.builder()
                .id(c.getId())
                .customerId(c.getCustomerId())
                .storeId(c.getStoreId())
                .orderId(c.getOrderId())
                .subject(c.getSubject())
                .unreadCount(unreadCount)
                .createdAt(c.getCreatedAt())
                .updatedAt(c.getUpdatedAt())
                .build();
    }

    private MessageDto toMessageDto(Message m) {
        return MessageDto.builder()
                .id(m.getId())
                .conversationId(m.getConversationId())
                .senderId(m.getSenderId())
                .senderType(m.getSenderType())
                .content(m.getContent())
                .isRead(m.getIsRead())
                .createdAt(m.getCreatedAt())
                .build();
    }
}
