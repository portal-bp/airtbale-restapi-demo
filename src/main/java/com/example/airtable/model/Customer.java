package com.example.airtable.model;

import java.util.List;

public record Customer(
        String id,
        String name,
        String email,
        String phone,
        List<String> taskIds
) {}
