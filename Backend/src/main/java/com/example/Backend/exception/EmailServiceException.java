package com.example.Backend.exception;

public class EmailServiceException extends RuntimeException {
    public EmailServiceException(String message) {
        super(message);
    }
    public EmailServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}