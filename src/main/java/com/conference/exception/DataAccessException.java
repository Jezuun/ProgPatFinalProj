package com.conference.exception;

/**
 * This is the Data Access Exception class
 *
 * @author Jesse
 */
public class DataAccessException extends RuntimeException {
    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}