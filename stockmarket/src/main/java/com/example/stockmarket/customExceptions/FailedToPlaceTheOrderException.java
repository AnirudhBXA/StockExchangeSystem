package com.example.stockmarket.customExceptions;

public class FailedToPlaceTheOrderException extends RuntimeException {
    public FailedToPlaceTheOrderException(String message) {
        super(message);
    }
}
