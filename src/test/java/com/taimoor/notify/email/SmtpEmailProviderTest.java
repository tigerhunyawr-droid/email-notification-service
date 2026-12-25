package com.taimoor.notify.email;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.Test;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;

/**
 * {@link JavaMailSender#send(jakarta.mail.internet.MimeMessage)} throws
 * Spring's runtime {@link MailSendException} on connect/auth failure — not
 * the checked {@code MessagingException}. The provider must translate it
 * into {@link EmailSendException} so the delivery service can retry and
 * dead-letter instead of leaking a 500.
 */
class SmtpEmailProviderTest {

    @Test
    void mailSendExceptionIsTranslatedToEmailSendException() {
        JavaMailSender mailSender = mock(JavaMailSender.class);
        MimeMessage mimeMessage = mock(MimeMessage.class);
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
        doThrow(new MailSendException("Mail server connection failed"))
                .when(mailSender).send(any(MimeMessage.class));

        SmtpEmailProvider provider = new SmtpEmailProvider(mailSender);

        assertThatThrownBy(() -> provider.send(new OutgoingEmail(
                "taimoor@example.com", "Subject", "<p>Hi</p>", "Hi")))
                .isInstanceOf(EmailSendException.class);
    }
}
