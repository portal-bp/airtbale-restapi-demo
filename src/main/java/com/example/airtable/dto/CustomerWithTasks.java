package com.example.airtable.dto;

import com.example.airtable.model.Customer;
import com.example.airtable.model.Task;

import java.util.List;

public record CustomerWithTasks(Customer customer, List<Task> tasks) {}
