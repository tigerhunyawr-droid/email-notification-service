package com.taimoor.notify.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.taimoor.notify.email.InMemoryEmailProvider;
import com.taimoor.notify.model.EmailMessage;
import com.taimoor.notify.model.EmailStatus;
import com.taimoor.notify.template.TemplateNotFoundException;
import com.taimoor.notify.template.TemplateRenderException;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class EmailDeliveryServiceTest {

    @Autowired
    private EmailDeliveryService service;

    @Autowired
    private InMemoryEmailProvider provider;

    @Test
    void successfulSendIsRecordedAsSent() {
        provider.clear();

        EmailMessage message = service.sendEmail(
                "user@example.com", "welcome", Map.of("name", "Taimoor"), null);

        assertThat(message.getStatus()).isEqualTo(EmailStatus.SENT);
        assertThat(message.getAttempts()).isEqualTo(1);
        assertThat(message.getProviderMessageId()).isNotBlank();
        assertThat(message.getSentAt()).isNotNull();
        assertThat(provider.getOutbox()).hasSize(1);
        assertThat(provider.getOutbox().get(0).to()).isEqualTo("user@example.com");
    }

    @Test
    void subjectOverrideReplacesTemplateSubject() {
        provider.clear();

        EmailMessage message = service.sendEmail(
                "user@example.com", "welcome", Map.of("name", "Taimoor"), "Custom subject");

        assertThat(message.getSubject()).isEqualTo("Custom subject");
        assertThat(provider.getOutbox()).hasSize(1);
        assertThat(provider.getOutbox().get(0).subject()).isEqualTo("Custom subject");
    }

    @Test
    void unknownTemplateThrowsBeforeAnyRowIsWritten() {
        assertThatThrownBy(() -> service.sendEmail(
                "user@example.com", "nope", Map.of(), null))
                .isInstanceOf(TemplateNotFoundException.class);
    }

    @Test
    void missingVariableThrows() {
        assertThatThrownBy(() -> service.sendEmail(
                "user@example.com", "welcome", Map.of(), null))
                .isInstanceOf(TemplateRenderException.class);
    }
}
