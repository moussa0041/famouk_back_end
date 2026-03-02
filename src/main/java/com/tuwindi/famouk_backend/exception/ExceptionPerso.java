package com.tuwindi.famouk_backend.exception;

public abstract class ExceptionPerso extends RuntimeException {
    public ExceptionPerso(String message) {
        super(message);
    }
}