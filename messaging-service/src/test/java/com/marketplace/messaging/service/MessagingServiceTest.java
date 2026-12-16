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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MessagingServiceTest {

    private static final UUID CUSTOMER1 = UUID.fromString("33333333-3333-3333-3333-333333333333");
    private static final UUID STORE1 = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");
    private static final UUID ORDER1 = UUID.fromString("f0000000-0000-0000-0000-000000000001");
    private static final UUID CONVO1 = UUID.fromString("cc000000-0000-0000-0000-000000000001");

    @Mock
    private ConversationRepository conversationRepository;
    @Mock
    private MessageRepository messageRepository;
    @Mock
    private MessageEventPublisher eventPublisher;
    @Mock
    private MessageBroadcaster broadcaster;

    private MessagingService service;

    @BeforeEach
    void setUp() {
        service = new MessagingService(conversationRepository, messageRepository, eventPublisher, broadcaster);
    }

    private static Conversation conversation(UUID id, UUID customer, UUID store, UUID order) {
        return Conversation.builder()
                .id(id)
                .customerId(customer)
                .storeId(store)
                .orderId(order)
                .subject("test")
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
    }

    @Test
    void createConversation_resumesExistingWhenAnchoredToOrder() {
        Conversation existing = conversation(CONVO1, CUSTOMER1, STORE1, ORDER1);
        CreateConversationRequest request = CreateConversationRequest.builder().orderId(ORDER1).subject("hi").build();
        when(conversationRepository.findByCustomerIdAndStoreIdAndOrderId(CUSTOMER1, STORE1, ORDER1))
                .thenReturn(Optional.of(existing));
        when(messageRepository.countByConversationIdAndSenderIdNotAndIsReadFalse(CONVO1, CUSTOMER1)).thenReturn(0);

        ConversationDto dto = service.createConversation(CUSTOMER1, STORE1, request);
        assertThat(dto.getId()).isEqualTo(CONVO1);
        assertThat(dto.getUnreadCount()).isEqualTo(0);
        verify(conversationRepository, never()).save(any());
    }

    @Test
    void createConversation_createsNewWhenAnchoredToOrder() {
        CreateConversationRequest request = CreateConversationRequest.builder().orderId(ORDER1).build();
        when(conversationRepository.findByCustomerIdAndStoreIdAndOrderId(CUSTOMER1, STORE1, ORDER1))
                .thenReturn(Optional.empty());
        when(conversationRepository.save(any(Conversation.class))).thenAnswer(inv -> inv.getArgument(0));

        ConversationDto dto = service.createConversation(CUSTOMER1, STORE1, request);
        assertThat(dto.getCustomerId()).isEqualTo(CUSTOMER1);
        assertThat(dto.getStoreId()).isEqualTo(STORE1);
        assertThat(dto.getOrderId()).isEqualTo(ORDER1);
        verify(conversationRepository).save(any());
    }

    @Test
    void createConversation_noOrderResumesGeneralThread() {
        // A general thread (orderId == null) already exists for this customer/store.
        Conversation general = conversation(CONVO1, CUSTOMER1, STORE1, null);
        when(conversationRepository.findByCustomerId(CUSTOMER1)).thenReturn(List.of(general));
        when(messageRepository.countByConversationIdAndSenderIdNotAndIsReadFalse(CONVO1, CUSTOMER1)).thenReturn(2);

        ConversationDto dto = service.createConversation(CUSTOMER1, STORE1, new CreateConversationRequest());
        assertThat(dto.getId()).isEqualTo(CONVO1);
        assertThat(dto.getUnreadCount()).isEqualTo(2);
        verify(conversationRepository, never()).save(any());
    }

    @Test
    void sendMessage_asCustomerTrimsContentAndPublishes() {
        Conversation conv = conversation(CONVO1, CUSTOMER1, STORE1, ORDER1);
        SendMessageRequest request = SendMessageRequest.builder()
                .conversationId(CONVO1)
                .content("  hello there  ")
                .build();
        when(conversationRepository.findById(CONVO1)).thenReturn(Optional.of(conv));
        when(messageRepository.save(any(Message.class))).thenAnswer(inv -> {
            Message m = inv.getArgument(0);
            m.setId(UUID.randomUUID());
            m.setCreatedAt(Instant.now());
            return m;
        });

        MessageDto dto = service.sendMessage(CUSTOMER1, STORE1, true, request);

        assertThat(dto.getSenderId()).isEqualTo(CUSTOMER1);
        assertThat(dto.getSenderType()).isEqualTo("CUSTOMER");
        assertThat(dto.getContent()).isEqualTo("hello there");
        ArgumentCaptor<MessageSentEvent> cap = ArgumentCaptor.forClass(MessageSentEvent.class);
        verify(eventPublisher).publishMessageSent(cap.capture());
        assertThat(cap.getValue().getReceiverId()).isEqualTo(STORE1);
        verify(broadcaster).broadcast(eq(dto), eq("CUSTOMER"), eq("hello there"));
    }

    @Test
    void sendMessage_customerCannotImpersonateAnotherConversation() {
        Conversation conv = conversation(CONVO1, CUSTOMER1, STORE1, ORDER1);
        SendMessageRequest request = SendMessageRequest.builder().conversationId(CONVO1).content("x").build();
        when(conversationRepository.findById(CONVO1)).thenReturn(Optional.of(conv));
        UUID intruder = UUID.randomUUID();

        assertThatThrownBy(() -> service.sendMessage(intruder, STORE1, true, request))
                .isInstanceOf(ForbiddenException.class)
                .hasMessageContaining("not a participant");
    }

    @Test
    void sendMessage_sellerSideUsesStoreIdAsSender() {
        Conversation conv = conversation(CONVO1, CUSTOMER1, STORE1, ORDER1);
        SendMessageRequest request = SendMessageRequest.builder().conversationId(CONVO1).content("bonjour").build();
        when(conversationRepository.findById(CONVO1)).thenReturn(Optional.of(conv));
        when(messageRepository.save(any(Message.class))).thenAnswer(inv -> inv.getArgument(0));

        MessageDto dto = service.sendMessage(UUID.randomUUID(), STORE1, false, request);
        assertThat(dto.getSenderId()).isEqualTo(STORE1);
        assertThat(dto.getSenderType()).isEqualTo("SELLER");
    }

    @Test
    void sendMessage_sellerCannotAnswerForeignStore() {
        Conversation conv = conversation(CONVO1, CUSTOMER1, STORE1, ORDER1);
        SendMessageRequest request = SendMessageRequest.builder().conversationId(CONVO1).content("x").build();
        when(conversationRepository.findById(CONVO1)).thenReturn(Optional.of(conv));
        UUID otherStore = UUID.randomUUID();

        assertThatThrownBy(() -> service.sendMessage(UUID.randomUUID(), otherStore, false, request))
                .isInstanceOf(ForbiddenException.class)
                .hasMessageContaining("do not manage");
    }

    @Test
    void sendMessage_missingConversationThrowsNotFound() {
        SendMessageRequest request = SendMessageRequest.builder().conversationId(CONVO1).content("x").build();
        when(conversationRepository.findById(CONVO1)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.sendMessage(CUSTOMER1, STORE1, true, request))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getConversationMessages_enforcesParticipation() {
        Conversation conv = conversation(CONVO1, CUSTOMER1, STORE1, ORDER1);
        when(conversationRepository.findById(CONVO1)).thenReturn(Optional.of(conv));

        // Wrong customer, so participation check must fail before any message lookup.
        UUID intruder = UUID.randomUUID();
        assertThatThrownBy(() -> service.getConversationMessages(intruder, STORE1, true, CONVO1))
                .isInstanceOf(ForbiddenException.class);
    }

    @Test
    void markConversationRead_marksUnreadMessagesFromOtherSide() {
        Conversation conv = conversation(CONVO1, CUSTOMER1, STORE1, ORDER1);
        Message unread = Message.builder()
                .id(UUID.randomUUID())
                .conversationId(CONVO1)
                .senderId(STORE1)
                .senderType("SELLER")
                .content("hi")
                .isRead(false)
                .build();
        when(conversationRepository.findById(CONVO1)).thenReturn(Optional.of(conv));
        when(messageRepository.findByConversationIdAndSenderIdNotAndIsReadFalse(CONVO1, CUSTOMER1))
                .thenReturn(List.of(unread));
        when(messageRepository.saveAll(List.of(unread))).thenReturn(List.of(unread));

        service.markConversationRead(CUSTOMER1, STORE1, true, CONVO1);

        assertThat(unread.getIsRead()).isTrue();
        verify(messageRepository).saveAll(List.of(unread));
    }
}
