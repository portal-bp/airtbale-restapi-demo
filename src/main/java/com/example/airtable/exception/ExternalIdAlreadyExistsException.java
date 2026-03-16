package com.example.airtable.exception;

public class ExternalIdAlreadyExistsException extends RuntimeException {
    public ExternalIdAlreadyExistsException(String externalId) {
        super("A record with externalId '" + externalId + "' already exists");
    }
}

