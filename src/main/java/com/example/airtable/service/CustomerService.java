package com.example.airtable.service;

import com.example.airtable.dto.AirtableResponse;
import com.example.airtable.model.Customer;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class CustomerService extends AirtableBaseService<Customer> {

    public CustomerService(@Qualifier("customerClient") WebClient customerWebClient) {
        super(customerWebClient);
    }

    public Mono<List<Customer>> getCustomers() {
        return list().map(records ->
                records.stream()
                        .map(r -> mapRecord(r, Customer.class))
                        .toList()
        );
    }

    public Mono<Customer> getCustomerById(String id) {
        return get(id, Customer.class);
    }

    public Mono<Customer> createCustomer(Customer customer) {
        return create(toFields(customer), Customer.class);
    }

    public Mono<Customer> patchCustomer(String id, Customer partial) {
        Map<String, Object> fields = nonNullFields(toFields(partial));
        return patch(id, fields, Customer.class);
    }

    public Mono<Void> deleteCustomer(String id) {
        return delete(id);
    }

    @Override
    protected Customer mapRecord(AirtableResponse.AirtableRecord r, Class<Customer> type) {
        Map<String, Object> f = r.fields();
        return new Customer(
                r.id(),
                (String) f.get("Name"),
                (String) f.get("Phone"),
                (String) f.get("Email"),
                extractLinkedIds(f.get("Tasks"))
        );
    }

    private Map<String, Object> toFields(Customer c) {
        Map<String, Object> map = new HashMap<>();
        map.put("Name", c.name());
        map.put("Email", c.email());
        map.put("Phone", c.phone());
        map.put("Tasks", c.taskIds());
        return map;
    }

    private List<String> extractLinkedIds(Object value) {
        if (value instanceof List<?> list) {
            return list.stream().map(String::valueOf).toList();
        }
        return List.of();
    }

    private Map<String, Object> nonNullFields(Map<String, Object> fields) {
        return fields.entrySet().stream()
                .filter(e -> e.getValue() != null)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }
}