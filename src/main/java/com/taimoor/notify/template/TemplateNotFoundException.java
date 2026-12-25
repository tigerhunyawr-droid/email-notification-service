package com.taimoor.notify.template;

/** Thrown when a caller asks for a template key that does not exist. */
public class TemplateNotFoundException extends RuntimeException {

    public TemplateNotFoundException(String templateKey) {
        super("Unknown email template: '" + templateKey + "'. Known templates: "
                + TemplateRegistry.keys());
    }
}
