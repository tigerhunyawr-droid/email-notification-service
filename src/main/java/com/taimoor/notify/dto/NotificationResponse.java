package com.taimoor.notify.dto;

import com.taimoor.notify.model.Channel;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;

/** Response for a single notification (list and mark-read endpoints). */
public record NotificationResponse(
        UUID id,
        String userId,
        String title,
        String body,
        Set<Channel> channels,
        boolean read,
        String emailMessageId,
        Instant createdAt) {
}
