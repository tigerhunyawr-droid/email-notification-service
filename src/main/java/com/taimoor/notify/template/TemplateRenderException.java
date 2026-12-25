package com.taimoor.notify.template;

/** Thrown when a template cannot be rendered — e.g. a variable is missing. */
public class TemplateRenderException extends RuntimeException {

    public TemplateRenderException(String message) {
        super(message);
    }
}
