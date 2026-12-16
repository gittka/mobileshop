package com.marketplace.messaging.controller;

import com.marketplace.common.dto.ApiResponse;
import com.marketplace.common.security.JwtUserDetails;
import com.marketplace.messaging.dto.ConversationDto;
import com.marketplace.messaging.dto.CreateConversationRequest;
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
 * Customer-side conversation endpoints: open and list conversations with
 * stores the customer has ordered from (or may contact).
 */
@RestController
@RequestMapping("/api/v1/conversations")
@RequiredArgsConstructor
@Tag(name = "Conversation API", description = "Customer conversation endpoints")
public class ConversationController {

    private final MessagingService messagingService;

    @PostMapping("/{storeId}")
    @Operation(summary = "Create (or resume) a conversation with a store",
            description = "One thread per (customer, store, order) triple; repeat calls resume the existing thread.")
    public ResponseEntity<ApiResponse<ConversationDto>> createConversation(
            @PathVariable UUID storeId,
            @RequestBody(required = false) @Valid CreateConversationRequest request,
            @AuthenticationPrincipal JwtUserDetails user) {
        ConversationDto dto = messagingService.createConversation(user.getUserId(), storeId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(dto, "Conversation opened"));
    }

    @GetMapping
    @Operation(summary = "List my conversations")
    public ResponseEntity<ApiResponse<List<ConversationDto>>> myConversations(
            @AuthenticationPrincipal JwtUserDetails user) {
        return ResponseEntity.ok(ApiResponse.success(messagingService.listCustomerConversations(user.getUserId())));
    }

    @PostMapping("/{conversationId}/read")
    @Operation(summary = "Mark all messages in a conversation as read")
    public ResponseEntity<ApiResponse<Void>> markRead(
            @PathVariable UUID conversationId,
            @AuthenticationPrincipal JwtUserDetails user) {
        messagingService.markConversationRead(user.getUserId(), null, true, conversationId);
        return ResponseEntity.ok(ApiResponse.success(null, "Conversation marked as read"));
    }
}
