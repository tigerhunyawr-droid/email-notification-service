package com.taimoor.notify.template;

/** One email template: subject plus HTML and plain-text bodies. */
public record EmailTemplate(String key, String subject, String htmlBody, String textBody) {
}
