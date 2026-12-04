package com.recipenest.exception;

public class UnauthorizedActionException extends ServiceException {
    public UnauthorizedActionException(String message) {
        super(message);
    }
}