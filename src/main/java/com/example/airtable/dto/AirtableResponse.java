package com.example.airtable.dto;

import java.util.List;
import java.util.Map;

public record AirtableResponse(
        List<AirtableRecord> records
) {
    public record AirtableRecord(
            String id,
            Map<String, Object> fields
    ) {}
}
