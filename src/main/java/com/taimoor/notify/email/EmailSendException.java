package com.taimoor.notify.email;

/**
 * Thrown when a provider could not send a message (SMTP down, bad
 * credentials, rejected recipient, ...). The delivery service treats this
 * as retryable: it retries with backoff and dead-letters only after the
 * configured number of attempts.
 */
public class EmailSendException extends RuntimeException {

    public EmailSendException(String message) {
        super(message);
    }

    public EmailSendException(String message, Throwable cause) {
        super(message, cause);
    }
}
