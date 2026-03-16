package com.example.airtable.service;

import com.example.airtable.dto.AirtableRequest;
import com.example.airtable.dto.AirtableResponse;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

public abstract class AirtableBaseService<T> {

    protected final WebClient webClient;

    protected AirtableBaseService(WebClient webClient) {
        this.webClient = webClient;
    }

    public Mono<List<AirtableResponse.AirtableRecord>> list() {
        return webClient.get()
                .retrieve()
                .bodyToMono(AirtableResponse.class)
                .map(AirtableResponse::records)
                .defaultIfEmpty(List.of());
    }

    public Mono<T> create(Map<String, Object> fields, Class<T> type) {
        return webClient.post()
                .bodyValue(new AirtableRequest(fields))
                .retrieve()
                .bodyToMono(AirtableResponse.AirtableRecord.class)
                .map(record -> mapRecord(record, type));
    }

    public Mono<T> get(String id, Class<T> type) {
        return webClient.get()
                .uri("/{id}", id)
                .retrieve()
                .bodyToMono(AirtableResponse.AirtableRecord.class)
                .map(record -> mapRecord(record, type));
    }

    public Mono<T> patch(String id, Map<String, Object> fields, Class<T> type) {
        return webClient.patch()
                .uri("/{id}", id)
                .bodyValue(new AirtableRequest(fields))
                .retrieve()
                .bodyToMono(AirtableResponse.AirtableRecord.class)
                .map(record -> mapRecord(record, type));
    }

    public Mono<Void> delete(String id) {
        return webClient.delete()
                .uri("/{id}", id)
                .retrieve()
                .bodyToMono(Void.class);
    }

    protected abstract T mapRecord(AirtableResponse.AirtableRecord record, Class<T> type);
}