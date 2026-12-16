package com.marketplace.messaging.controller;

import com.marketplace.common.dto.ApiResponse;
import com.marketplace.common.security.JwtUserDetails;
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
 * Customer-side message endpoints. The caller's side of the conversation is
 * fixed to CUSTOMER; the seller side has its own controller.
 */
@RestController
@RequestMapping("/api/v1/messages")
@RequiredArgsConstructor
@Tag(name = "Message API", description = "Customer messaging endpoints")
public class MessageController {

    private final MessagingService messagingService;

    @PostMapping
    @Operation(summary = "Send a message in one of my conversations")
    public ResponseEntity<ApiResponse<MessageDto>> send(
            @RequestBody @Valid SendMessageRequest request,
            @AuthenticationPrincipal JwtUserDetails user) {
        MessageDto dto = messagingService.sendMessage(user.getUserId(), null, true, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(dto, "Message sent"));
    }

    @GetMapping("/conversation/{conversationId}")
    @Operation(summary = "Read a conversation I participate in")
    public ResponseEntity<ApiResponse<List<MessageDto>>> conversation(
            @PathVariable UUID conversationId,
            @AuthenticationPrincipal JwtUserDetails user) {
        List<MessageDto> messages = messagingService.getConversationMessages(user.getUserId(), null, true, conversationId);
        return ResponseEntity.ok(ApiResponse.success(messages));
    }
}
