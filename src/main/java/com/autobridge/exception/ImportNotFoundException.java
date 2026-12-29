package com.autobridge.exception;

public class ImportNotFoundException extends RuntimeException {
    public ImportNotFoundException(Long id) {
        super("No import record with id " + id);
    }
}
