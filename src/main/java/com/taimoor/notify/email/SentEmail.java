package com.taimoor.notify.email;

import java.time.Instant;

/** One email a provider accepted, as the provider saw it. */
public record SentEmail(String to, String subject, String htmlBody, String textBody,
                        String providerMessageId, Instant sentAt) {
}
