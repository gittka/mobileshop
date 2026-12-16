package com.marketplace.messaging.controller;

import com.marketplace.common.dto.ApiResponse;
import com.marketplace.common.security.JwtUserDetails;
import com.marketplace.messaging.dto.ConversationDto;
import com.marketplace.messaging.dto.MessageDto;
import com.marketplace.messaging.dto.SendMessageRequest;
import com.marketplace.messaging.service.MessagingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Seller-side messaging: a seller (or admin) sees and answers only the
 * conversations of their own store. The sender identity used is the store
 * id, so replies are attributable to the store, not to the individual staff
 * account.
 */
@RestController
@RequestMapping("/api/v1/seller/conversations")
@RequiredArgsConstructor
@Tag(name = "Seller Conversation API", description = "Seller messaging endpoints")
public class SellerConversationController {

    private final MessagingService messagingService;

    @GetMapping
    @Operation(summary = "List conversations of my store")
    public ResponseEntity<ApiResponse<List<ConversationDto>>> storeConversations(
            @AuthenticationPrincipal JwtUserDetails user) {
        return ResponseEntity.ok(ApiResponse.success(messagingService.listStoreConversations(user.getStoreId())));
    }

    @PostMapping("/messages")
    @Operation(summary = "Reply in one of my store's conversations")
    public ResponseEntity<ApiResponse<MessageDto>> send(
            @RequestBody @Valid SendMessageRequest request,
            @AuthenticationPrincipal JwtUserDetails user) {
        MessageDto dto = messagingService.sendMessage(null, user.getStoreId(), false, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(dto, "Message sent"));
    }

    @GetMapping("/{conversationId}/messages")
    @Operation(summary = "Read one of my store's conversations")
    public ResponseEntity<ApiResponse<List<MessageDto>>> messages(
            @PathVariable UUID conversationId,
            @AuthenticationPrincipal JwtUserDetails user) {
        List<MessageDto> messages = messagingService.getConversationMessages(null, user.getStoreId(), false, conversationId);
        return ResponseEntity.ok(ApiResponse.success(messages));
    }

    @PostMapping("/{conversationId}/read")
    @Operation(summary = "Mark one of my store's conversations as read")
    public ResponseEntity<ApiResponse<Void>> markRead(
            @PathVariable UUID conversationId,
            @AuthenticationPrincipal JwtUserDetails user) {
        messagingService.markConversationRead(null, user.getStoreId(), false, conversationId);
        return ResponseEntity.ok(ApiResponse.success(null, "Conversation marked as read"));
    }
}
