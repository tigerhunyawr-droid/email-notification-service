package com.taimoor.notify.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.taimoor.notify.email.EmailProvider;
import com.taimoor.notify.email.EmailSendException;
import com.taimoor.notify.email.OutgoingEmail;
import com.taimoor.notify.model.EmailMessage;
import com.taimoor.notify.model.EmailStatus;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

/**
 * Retry behaviour with a controllable provider: it fails the first N sends,
 * then succeeds. Backoff is 0 in tests (see test application.properties),
 * so these tests run instantly.
 */
@SpringBootTest
class EmailDeliveryServiceRetryTest {

    /** Fails the next N sends, then succeeds. */
    static class FlakyEmailProvider implements EmailProvider {
        private final AtomicInteger failuresLeft = new AtomicInteger(0);

        void failNext(int n) {
            failuresLeft.set(n);
        }

        @Override
        public String send(OutgoingEmail email) {
            if (failuresLeft.getAndDecrement() > 0) {
                throw new EmailSendException("SMTP connection refused (test)");
            }
            return "test-" + UUID.randomUUID();
        }
    }

    @TestConfiguration
    static class TestProviderConfig {
        @Bean
        @Primary
        FlakyEmailProvider flakyEmailProvider() {
            return new FlakyEmailProvider();
        }
    }

    @Autowired
    private EmailDeliveryService service;

    @Autowired
    private FlakyEmailProvider provider;

    @Test
    void retriesAfterTransientFailuresThenSucceeds() {
        provider.failNext(2);

        EmailMessage message = service.sendEmail(
                "user@example.com", "welcome", Map.of("name", "Taimoor"), null);

        assertThat(message.getStatus()).isEqualTo(EmailStatus.SENT);
        assertThat(message.getAttempts()).isEqualTo(3);
        // A later success clears the stale error from the failed attempts.
        assertThat(message.getLastError()).isNull();
    }

    @Test
    void exhaustingAttemptsDeadLettersTheMessage() {
        provider.failNext(100);

        EmailMessage message = service.sendEmail(
                "user@example.com", "welcome", Map.of("name", "Taimoor"), null);

        assertThat(message.getStatus()).isEqualTo(EmailStatus.DEAD_LETTER);
        assertThat(message.getAttempts()).isEqualTo(3);
        assertThat(message.getLastError()).contains("SMTP connection refused");
        assertThat(message.getSentAt()).isNull();
    }
}
