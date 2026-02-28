package ru.belov.todolistmanager.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.belov.todolistmanager.model.Task;
import ru.belov.todolistmanager.service.TaskService;

import java.util.List;
import java.util.UUID;

/**
 * REST-контроллер для управления задачами {@link Task}.
 * <p>
 * Предоставляет стандартные CRUD операции через следующие эндпоинты:
 * </p>
 * <ul>
 *     <li>GET /api/tasks - получить все задачи</li>
 *     <li>GET /api/tasks/{id} - получить задачу по ID</li>
 *     <li>POST /api/tasks - создать новую задачу</li>
 *     <li>PUT /api/tasks/{id} - обновить задачу по ID</li>
 *     <li>DELETE /api/tasks/{id} - удалить задачу по ID</li>
 * </ul>
 * <p>
 */
@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {
    private final TaskService taskService;

    @GetMapping
    public ResponseEntity<List<Task>> getTasks() {
        return ResponseEntity.ok(taskService.getTasks());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Task> getTaskById(@PathVariable UUID id) {
        return ResponseEntity.ok(taskService.findTask(id));
    }

    @PostMapping
    public ResponseEntity<Task> createTask(@RequestBody Task task) {
        return ResponseEntity.ok(taskService.createTask(task));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Task> updateTask(@PathVariable UUID id,
                                           @RequestBody Task task) {
        return ResponseEntity.ok(taskService.updateTask(id, task));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Task> deleteTask(@PathVariable UUID id) {
        return ResponseEntity.ok(taskService.deleteTask(id));
    }
}
