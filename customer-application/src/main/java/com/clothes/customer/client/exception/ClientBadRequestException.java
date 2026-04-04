package com.clothes.customer.client.exception;

import java.util.List;

public class ClientBadRequestException extends RuntimeException {

    private final List<String> errors;

    public ClientBadRequestException(String message, Throwable cause, List<String> errors) {
        super(message, cause);
        this.errors = errors;
    }

    public List<String> getErrors() {
        return errors;
    }
}
