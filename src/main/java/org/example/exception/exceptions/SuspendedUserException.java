package org.example.exception.exceptions;

public class SuspendedUserException extends RuntimeException {
    public SuspendedUserException(String message) {
        super(message);
    }
}
