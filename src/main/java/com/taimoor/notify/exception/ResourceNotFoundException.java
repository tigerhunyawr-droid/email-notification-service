package com.taimoor.notify.service;

/** Thrown when a requested resource (email, notification) does not exist. */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String resource, String id) {
        super(resource + " not found: " + id);
    }
}
