package com.taimoor.notify;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import com.taimoor.notify.config.NotificationProperties;

/**
 * Day 5 — Email + Notification Service.
 *
 * <p>Transactional email (templated, via a pluggable provider) plus in-app
 * notifications with per-user channel preferences. The default email
 * provider is in-memory, so local development and tests never send real
 * mail; set {@code notify.email.provider=smtp} with {@code spring.mail.*}
 * properties to send for real.
 */
@SpringBootApplication
@EnableConfigurationProperties(NotificationProperties.class)
public class NotifyApplication {

    public static void main(String[] args) {
        SpringApplication.run(NotifyApplication.class, args);
    }
}
