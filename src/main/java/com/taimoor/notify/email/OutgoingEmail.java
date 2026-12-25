package com.taimoor.notify.email;

/**
 * One rendered email, ready to hand to a provider. The HTML and plain-text
 * bodies carry the same content: plain text is the fallback for clients
 * that cannot render HTML.
 */
public record OutgoingEmail(String to, String subject, String htmlBody, String textBody) {
}
