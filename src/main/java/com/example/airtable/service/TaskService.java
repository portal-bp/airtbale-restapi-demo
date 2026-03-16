package com.example.airtable.service;

import com.example.airtable.dto.AirtableResponse;
import com.example.airtable.exception.ExternalIdAlreadyExistsException;
import com.example.airtable.exception.InvalidTaskDataException;
import com.example.airtable.model.Task;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class TaskService extends AirtableBaseService<Task> {

    private static final Set<String> VALID_STATUSES = Set.of("Todo", "In Progress", "Done");

    public TaskService(@Qualifier("taskClient") WebClient taskWebClient) {
        super(taskWebClient);
    }

    public Mono<List<Task>> getTasks() {
        return webClient.get()
                .retrieve()
                .bodyToMono(AirtableResponse.class)
                .map(AirtableResponse::records)
                .defaultIfEmpty(List.of())
                .map(records -> records.stream()
                        .map(r -> mapRecord(r, Task.class))
                        .toList());
    }

    public Mono<Task> getTaskById(String id) {
        return get(id, Task.class);
    }

    public Mono<Task> createTask(Task task) {
        validateTask(task, false);
        return ensureExternalIdUnique(task)
                .map(this::toAirtableFields)
                .flatMap(fields -> create(fields, Task.class));
    }

    public Mono<Task> patchTask(String id, Task partialTask) {
        validateTask(partialTask, true);

        Map<String, Object> fields = nonNullFields(toAirtableFields(partialTask));
        if (fields.isEmpty()) {
            throw new InvalidTaskDataException("PATCH must include at least one field");
        }

        return patch(id, fields, Task.class);
    }

    public Mono<Void> deleteTask(String id) {
        return delete(id);
    }

    @Override
    protected Task mapRecord(AirtableResponse.AirtableRecord record, Class<Task> type) {
        return new Task(
                record.id(),
                (String) record.fields().get("Task Name"),
                (String) record.fields().get("Owner"),
                (String) record.fields().get("Status"),
                (String) record.fields().get("External ID"),
                extractSingleLinkedId(record.fields().get("Customer"))
        );
    }

    private String extractSingleLinkedId(Object value) {
        if (value instanceof List<?> list && !list.isEmpty()) {
            return (String) list.getFirst();
        }
        return null;
    }

    private Map<String, Object> toAirtableFields(Task task) {
        Map<String, Object> fields = new HashMap<>();
        fields.put("Task Name", task.taskName());
        fields.put("Owner", task.owner());
        fields.put("Status", task.status());
        fields.put("External ID", task.externalId());
        return fields;
    }

    private Map<String, Object> nonNullFields(Map<String, Object> fields) {
        return fields.entrySet().stream()
                .filter(e -> e.getValue() != null)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    private Mono<Task> ensureExternalIdUnique(Task task) {
        return getTasks()
                .flatMapMany(Flux::fromIterable)
                .filter(t -> task.externalId().equals(t.externalId()))
                .hasElements()
                .flatMap(exists -> exists
                        ? Mono.error(new ExternalIdAlreadyExistsException(task.externalId()))
                        : Mono.just(task));
    }

    private void validateTask(Task task, boolean partial) {
        if (!partial && (task.taskName() == null || task.taskName().isBlank())) {
            throw new InvalidTaskDataException("Task Name is required");
        }

        if (task.status() != null && !VALID_STATUSES.contains(task.status())) {
            throw new InvalidTaskDataException("Invalid status: " + task.status());
        }
    }
}