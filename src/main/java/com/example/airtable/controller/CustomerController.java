package com.example.airtable.controller;

import com.example.airtable.model.Customer;
import com.example.airtable.model.Task;
import com.example.airtable.service.CustomerService;
import com.example.airtable.service.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;
    private final TaskService taskService;

    @GetMapping
    public Mono<List<Customer>> getAll() {
        return customerService.getCustomers();
    }

    @GetMapping("/{id}")
    public Mono<Customer> getById(@PathVariable String id) {
        return customerService.getCustomerById(id);
    }

    @PostMapping
    public Mono<Customer> create(@RequestBody Customer customer) {
        return customerService.createCustomer(customer);
    }

    @PatchMapping("/{id}")
    public Mono<Customer> patch(@PathVariable String id, @RequestBody Customer partial) {
        return customerService.patchCustomer(id, partial);
    }

    @DeleteMapping("/{id}")
    public Mono<Void> delete(@PathVariable String id) {
        return customerService.deleteCustomer(id);
    }

    @GetMapping("/{id}/tasks")
    public Mono<List<Task>> getTasksForCustomer(@PathVariable String id) {
        return taskService.getTasks()
                .map(tasks -> tasks.stream()
                        .filter(t -> id.equals(t.customerId()))
                        .toList());
    }
}