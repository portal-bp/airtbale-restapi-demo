package com.example.airtable.dto;

import java.util.Map;

public record AirtableRequest(
        Map<String, Object> fields
) {}
