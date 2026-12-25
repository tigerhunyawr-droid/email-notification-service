package com.taimoor.notify.email;

/**
 * Sends one email. Implementations hide the transport: the in-memory
 * provider captures mail for local development and tests, the SMTP provider
 * sends it for real. The returned id is the provider's own message id.
 */
public interface EmailProvider {

    /**
     * Sends the email and returns the provider's message id.
     *
     * @throws EmailSendException if the message could not be sent
     */
    String send(OutgoingEmail email);
}
