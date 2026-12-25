package com.taimoor.notify.dto;

import com.taimoor.notify.model.Channel;
import java.util.Set;
import java.util.UUID;

/** Response for a notification send: what delivered and what was skipped. */
public record SendNotificationResponse(
        UUID notificationId,
        String userId,
        Set<Channel> deliveredChannels,
        Set<Channel> skippedChannels,
        String emailMessageId) {
}
