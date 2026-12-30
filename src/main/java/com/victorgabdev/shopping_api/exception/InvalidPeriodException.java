package com.victorgabdev.shopping_api.exception;

public class InvalidPeriodException extends RuntimeException {
    public InvalidPeriodException() {
        super("A data inicial não pode ser posterior à data final");
    }
}
