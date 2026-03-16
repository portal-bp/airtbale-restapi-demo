package com.example.airtable.model;

public record Task(
        String id,
        String taskName,
        String owner,
        String status,
        String externalId,
        String customerId
) {}
