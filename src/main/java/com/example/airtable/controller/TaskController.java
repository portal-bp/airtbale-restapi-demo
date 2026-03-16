package com.example.airtable.controller;

import com.example.airtable.model.Task;
import com.example.airtable.service.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @GetMapping
    public Mono<List<Task>> getAll() {
        return taskService.getTasks();
    }

    @GetMapping("/{id}")
    public Mono<Task> getById(@PathVariable String id) {
        return taskService.getTaskById(id);
    }

    @PostMapping
    public Mono<Task> create(@RequestBody Task task) {
        return taskService.createTask(task);
    }

    @PatchMapping("/{id}")
    public Mono<Task> patch(@PathVariable String id, @RequestBody Task partialTask) {
        return taskService.patchTask(id, partialTask);
    }

    @PutMapping("/{id}")
    public Mono<Task> put(@PathVariable String id, @RequestBody Task task) {
        return taskService.patchTask(id, task);
    }

    @DeleteMapping("/{id}")
    public Mono<Void> delete(@PathVariable String id) {
        return taskService.deleteTask(id);
    }
}
