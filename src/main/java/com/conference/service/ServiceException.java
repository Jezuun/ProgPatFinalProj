package com.conference.service;

/** A broken business rule. The message is a resource bundle key. */
public class ServiceException extends RuntimeException {
    public ServiceException(String messageKey) {
        super(messageKey);
    }
}
