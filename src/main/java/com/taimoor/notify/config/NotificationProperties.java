package com.taimoor.notify.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * All service settings, bound from {@code notify.*} properties.
 * Secrets always come from the environment — never from a committed file.
 */
@ConfigurationProperties(prefix = "notify")
public record NotificationProperties(
        /** Which email provider to use: {@code inmemory} (default) or {@code smtp}. */
        Email email,
        /** How many times a failed send is attempted before dead-lettering. */
        int maxAttempts,
        /** Base delay (ms) for exponential backoff between send attempts. */
        long backoffBaseMs,
        /** Per-IP rate limit on email/notification POST endpoints. */
        RateLimit rateLimit) {

    public NotificationProperties {
        if (email == null) {
            email = new Email("inmemory");
        }
        if (maxAttempts < 1) {
            throw new IllegalArgumentException("notify.max-attempts must be at least 1");
        }
        if (backoffBaseMs < 0) {
            throw new IllegalArgumentException("notify.backoff-base-ms must not be negative");
        }
        if (rateLimit == null) {
            rateLimit = new RateLimit(100, true);
        }
    }

    public record Email(String provider) {
        public Email {
            if (provider == null || provider.isBlank()) {
                provider = "inmemory";
            }
            if (!provider.equals("inmemory") && !provider.equals("smtp")) {
                throw new IllegalArgumentException(
                        "notify.email.provider must be 'inmemory' or 'smtp', was: " + provider);
            }
        }
    }

    public record RateLimit(int perMinute, boolean enabled) {
        public RateLimit {
            if (perMinute < 1) {
                throw new IllegalArgumentException("notify.rate-limit.per-minute must be at least 1");
            }
        }
    }
}
