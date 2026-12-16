package com.marketplace.notification.controller;

import com.marketplace.common.dto.ApiResponse;
import com.marketplace.common.dto.PageResponse;
import com.marketplace.common.security.JwtUserDetails;
import com.marketplace.notification.dto.NotificationDto;
import com.marketplace.notification.repository.NotificationRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

/**
 * In-app notification feed for the caller.
 *
 * <p>Ownership is the security boundary: a caller only ever sees rows
 * addressed to their own {@code userId}. ADMINs may read but the endpoint
 * stays read-only for everyone (there is no cross-user notification
 * mutation to begin with).
 */
@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
@Tag(name = "Notification API", description = "In-app notification feed for the authenticated user")
public class NotificationController {

    private final NotificationRepository notificationRepository;

    @GetMapping
    @Operation(summary = "List my notifications, most recent first")
    public ResponseEntity<ApiResponse<PageResponse<NotificationDto>>> myNotifications(
            @AuthenticationPrincipal JwtUserDetails user,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<NotificationDto> result = notificationRepository
                .findByRecipientIdOrderByCreatedAtDesc(user.getUserId(), PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id")))
                .map(NotificationDto::from);
        return ResponseEntity.ok(ApiResponse.success(PageResponse.fromPage(result)));
    }

    @GetMapping("/unread")
    @Operation(summary = "List my unread notifications")
    public ResponseEntity<ApiResponse<PageResponse<NotificationDto>>> myUnreadNotifications(
            @AuthenticationPrincipal JwtUserDetails user,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<NotificationDto> result = notificationRepository
                .findByRecipientIdAndIsReadFalseOrderByCreatedAtDesc(user.getUserId(),
                        PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id")))
                .map(NotificationDto::from);
        return ResponseEntity.ok(ApiResponse.success(PageResponse.fromPage(result)));
    }

    @GetMapping("/unread-count")
    @Operation(summary = "Number of unread notifications for the caller")
    public ResponseEntity<ApiResponse<Long>> unreadCount(@AuthenticationPrincipal JwtUserDetails user) {
        return ResponseEntity.ok(ApiResponse.success(
                notificationRepository.countByRecipientIdAndIsReadFalse(user.getUserId())));
    }

    @PostMapping("/{id}/read")
    @Operation(summary = "Mark one of my notifications as read")
    public ResponseEntity<ApiResponse<Void>> markRead(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtUserDetails user) {
        int updated = notificationRepository.markRead(id, user.getUserId(), Instant.now());
        if (updated == 0) {
            // Not mine (or already read): a 404 keeps the API closed — no
            // information leaks about other users' notification ids.
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Notification not found", "NOT_FOUND"));
        }
        return ResponseEntity.ok(ApiResponse.success(null, "Notification marked as read"));
    }

    @PostMapping("/read-all")
    @Operation(summary = "Mark all of my notifications as read")
    public ResponseEntity<ApiResponse<Void>> markAllRead(@AuthenticationPrincipal JwtUserDetails user) {
        int updated = notificationRepository.markAllRead(user.getUserId(), Instant.now());
        return ResponseEntity.ok(ApiResponse.success(null, updated + " notification(s) marked as read"));
    }

}
