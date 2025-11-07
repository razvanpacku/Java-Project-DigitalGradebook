package com.unibuc.pao;

public class MissingDataException extends UserServiceException {
    public MissingDataException(String message) {
        super(message);
    }
}
