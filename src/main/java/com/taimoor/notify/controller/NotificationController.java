package com.taimoor.notify.controller;

import com.taimoor.notify.dto.NotificationResponse;
import com.taimoor.notify.dto.PageResponse;
import com.taimoor.notify.dto.SendNotificationRequest;
import com.taimoor.notify.dto.SendNotificationResponse;
import com.taimoor.notify.model.Notification;
import com.taimoor.notify.service.NotificationService;
import jakarta.validation.Valid;
import java.util.Map;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * In-app + email notifications: send one, list a user's, count unread,
 * and mark read.
 */
@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @PostMapping
    public ResponseEntity<SendNotificationResponse> sendNotification(
            @Valid @RequestBody SendNotificationRequest request) {
        NotificationService.SendResult result = notificationService.sendNotification(
                request.userId(), request.title(), request.body(),
                request.channels(), request.email());
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(new SendNotificationResponse(
                result.notification().getId(), result.notification().getUserId(),
                result.delivered(), result.skipped(), result.notification().getEmailMessageId()));
    }

    @GetMapping
    public PageResponse<NotificationResponse> listNotifications(
            @RequestParam String userId,
            @RequestParam(defaultValue = "false") boolean unreadOnly,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<Notification> page = notificationService.listNotifications(userId, unreadOnly, pageable);
        return new PageResponse<>(
                page.map(NotificationController::toResponse).getContent(),
                page.getNumber(), page.getSize(), page.getTotalElements(),
                page.getTotalPages(), page.isFirst(), page.isLast());
    }

    @GetMapping("/unread-count")
    public Map<String, Object> unreadCount(@RequestParam String userId) {
        return Map.of("userId", userId,
                "unreadCount", notificationService.unreadCount(userId));
    }

    @PatchMapping("/{id}/read")
    public NotificationResponse markRead(@PathVariable UUID id) {
        return toResponse(notificationService.markRead(id));
    }

    @PostMapping("/mark-all-read")
    public Map<String, Object> markAllRead(@RequestParam String userId) {
        long marked = notificationService.markAllRead(userId);
        return Map.of("userId", userId, "markedRead", marked);
    }

    static NotificationResponse toResponse(Notification notification) {
        return new NotificationResponse(
                notification.getId(), notification.getUserId(), notification.getTitle(),
                notification.getBody(), notification.getChannels(), notification.isRead(),
                notification.getEmailMessageId(), notification.getCreatedAt());
    }
}
