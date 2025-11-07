package com.unibuc.pao;

public class InvalidUserException extends UserServiceException {
    public InvalidUserException(String message) {
        super(message);
    }
}
