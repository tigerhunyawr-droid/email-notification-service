package com.taimoor.notify.model;

/** Lifecycle of one email send attempt. */
public enum EmailStatus {
    /** Accepted and waiting for (or in the middle of) delivery. */
    QUEUED,
    /** The provider accepted the message. */
    SENT,
    /** A send attempt failed, but more attempts remain. */
    FAILED,
    /** All attempts failed — the message will not be retried automatically. */
    DEAD_LETTER
}
