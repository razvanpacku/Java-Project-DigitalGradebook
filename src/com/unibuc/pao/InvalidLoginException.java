package com.unibuc.pao;

public class InvalidLoginException extends UserServiceException {
    public InvalidLoginException(String message) {
        super(message);
    }
}
