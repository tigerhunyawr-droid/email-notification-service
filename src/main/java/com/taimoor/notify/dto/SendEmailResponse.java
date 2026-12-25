package com.taimoor.notify.dto;

import com.taimoor.notify.model.EmailStatus;
import java.time.Instant;
import java.util.UUID;

/** Response for a single email message (send result and status lookups). */
public record SendEmailResponse(
        UUID id,
        String recipient,
        String subject,
        String templateKey,
        EmailStatus status,
        int attempts,
        String providerMessageId,
        String lastError,
        Instant createdAt,
        Instant sentAt) {
}
