package com.conference.service;

//A broken business rule
public class ServiceException extends RuntimeException {
    public ServiceException(String messageKey) {
        super(messageKey);
    }
}
