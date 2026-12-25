package com.taimoor.notify.config;

import com.taimoor.notify.email.EmailProvider;
import com.taimoor.notify.email.InMemoryEmailProvider;
import com.taimoor.notify.email.SmtpEmailProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;

/**
 * Picks the email provider from {@code notify.email.provider}.
 *
 * <ul>
 *   <li>{@code inmemory} (default): mail is captured in a thread-safe
 *       outbox instead of being sent — safe for local development, demos
 *       and tests. Nothing ever leaves the machine.</li>
 *   <li>{@code smtp}: real mail via Spring's {@link JavaMailSender},
 *       configured with the standard {@code spring.mail.*} properties.</li>
 * </ul>
 */
@Configuration
public class EmailProviderConfig {

    @Bean
    @ConditionalOnProperty(name = "notify.email.provider", havingValue = "inmemory", matchIfMissing = true)
    public EmailProvider inMemoryEmailProvider() {
        return new InMemoryEmailProvider();
    }

    @Bean
    @ConditionalOnProperty(name = "notify.email.provider", havingValue = "smtp")
    public EmailProvider smtpEmailProvider(JavaMailSender mailSender) {
        return new SmtpEmailProvider(mailSender);
    }
}
