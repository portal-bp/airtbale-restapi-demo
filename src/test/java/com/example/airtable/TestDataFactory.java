package com.example.airtable;

import com.example.airtable.model.Customer;
import com.example.airtable.model.Task;

import java.util.List;
import java.util.UUID;

public class TestDataFactory {

    public static Customer newCustomer() {
        return new Customer(
                null,
                "Customer " + UUID.randomUUID(),
                "customer@example.com",
                "11111111111111111111",
                List.of()
        );
    }

    public static Task newTask(String customerId) {
        return new Task(
                null,
                "Task " + UUID.randomUUID(),
                "Ivan",
                "Todo",
                "ext-" + UUID.randomUUID(),
                customerId
        );
    }
}