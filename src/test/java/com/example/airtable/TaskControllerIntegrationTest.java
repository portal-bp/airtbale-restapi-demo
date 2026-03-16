package com.example.airtable;

import com.example.airtable.model.Task;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.reactive.server.WebTestClient;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class TaskControllerIntegrationTest {

    @Autowired
    private WebTestClient webTestClient;

    private String createdId;

    @Test
    @Order(1)
    void testCreateTask() {
        Task request = new Task(null, "Test Task", "Ivan", "Todo", "ext-123", "");

        webTestClient.post()
                .uri("/api/tasks")
                .bodyValue(request)
                .exchange()
                .expectStatus().isOk()
                .expectBody(Task.class)
                .value(task -> {
                    assertNotNull(task.id());
                    createdId = task.id();
                });
    }

    @Test
    @Order(2)
    void testGetTaskById() {
        webTestClient.get()
                .uri("/api/tasks/{id}", createdId)
                .exchange()
                .expectStatus().isOk()
                .expectBody(Task.class)
                .value(task -> assertEquals("Test Task", task.taskName()));
    }

    @Test
    @Order(3)
    void testPatchTask() {
        Task patch = new Task(null, null, null, "In Progress", null, null);

        webTestClient.patch()
                .uri("/api/tasks/{id}", createdId)
                .bodyValue(patch)
                .exchange()
                .expectStatus().isOk()
                .expectBody(Task.class)
                .value(task -> assertEquals("In Progress", task.status()));
    }

    @Test
    @Order(4)
    void testPutTask() {
        Task update = new Task(null, "Updated Task", "Ivan", "Done", "ext-123", null);

        webTestClient.put()
                .uri("/api/tasks/{id}", createdId)
                .bodyValue(update)
                .exchange()
                .expectStatus().isOk()
                .expectBody(Task.class)
                .value(task -> assertEquals("Updated Task", task.taskName()));
    }

    @Test
    @Order(5)
    void testGetAllTasks() {
        webTestClient.get()
                .uri("/api/tasks")
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(Task.class)
                .value(list -> assertFalse(list.isEmpty()));
    }

    @AfterAll
    void cleanup() {
        if (createdId != null) {
            webTestClient.delete()
                    .uri("/api/tasks/{id}", createdId)
                    .exchange()
                    .expectStatus().isOk();
        }
    }
}