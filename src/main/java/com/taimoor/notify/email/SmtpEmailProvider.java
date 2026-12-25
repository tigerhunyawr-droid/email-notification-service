package com.taimoor.notify.email;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;

/**
 * The real provider: sends via SMTP using Spring's {@link JavaMailSender},
 * configured with the standard {@code spring.mail.*} properties
 * ({@code spring.mail.host}, {@code spring.mail.port},
 * {@code spring.mail.username}, {@code spring.mail.password}).
 *
 * <p>Each message is sent as multipart/alternative — an HTML part for
 * clients that render it and a plain-text part for those that do not.
 */
public class SmtpEmailProvider implements EmailProvider {

    private final JavaMailSender mailSender;

    public SmtpEmailProvider(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Override
    public String send(OutgoingEmail email) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(email.to());
            helper.setSubject(email.subject());
            helper.setText(email.textBody(), email.htmlBody());
            mailSender.send(message);
            // SMTP has no message id of its own here; use the MIME id, or a
            // generated one if the provider did not set it.
            String messageId = message.getMessageID();
            return messageId != null ? messageId : "smtp-" + java.util.UUID.randomUUID();
        } catch (MessagingException | MailException ex) {
            // MimeMessageHelper throws the checked MessagingException;
            // JavaMailSender.send() throws Spring's runtime MailException
            // (e.g. MailSendException on connect/auth failure). Both mean
            // the send failed and must be retried by the caller.
            throw new EmailSendException("Failed to send email to " + email.to(), ex);
        }
    }
}
