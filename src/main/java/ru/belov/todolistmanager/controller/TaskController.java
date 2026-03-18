package ru.belov.todolistmanager.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.belov.todolistmanager.dto.RequestTaskDto;
import ru.belov.todolistmanager.dto.ResponseTaskDto;
import ru.belov.todolistmanager.mapper.TaskMapper;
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
 *     <li>GET /api/v1/tasks - получить все задачи</li>
 *     <li>GET /api/v1/tasks/{id} - получить задачу по ID</li>
 *     <li>POST /api/v1/tasks - создать новую задачу</li>
 *     <li>PUT /api/v1/tasks/{id} - обновить задачу по ID</li>
 *     <li>DELETE /api/v1/tasks/{id} - удалить задачу по ID</li>
 * </ul>
 * <p>
 */
@RestController
@RequestMapping("/api/v1/tasks")
@RequiredArgsConstructor
public class TaskController {
    private final TaskService taskService;
    private final TaskMapper taskMapper;

    @GetMapping
    public ResponseEntity<List<ResponseTaskDto>> getTasks() {
        return ResponseEntity.ok(taskService.getTasks()
                .stream()
                .map(taskMapper::toResponseDto)
                .toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResponseTaskDto> getTaskById(@PathVariable UUID id) {

        ResponseTaskDto responseTaskDto = taskMapper.toResponseDto(taskService.findTask(id));

        return ResponseEntity.ok(responseTaskDto);
    }

    @PostMapping
    public ResponseEntity<ResponseTaskDto> createTask(@Valid @RequestBody RequestTaskDto req) {

        Task task = taskMapper.toEntity(req);
        Task createdTask = taskService.createTask(task);
        ResponseTaskDto responseTaskDto = taskMapper.toResponseDto(createdTask);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(responseTaskDto);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ResponseTaskDto> updateTask(@PathVariable UUID id,
                                           @Valid @RequestBody RequestTaskDto req) {

        Task task = taskMapper.toEntity(req);
        Task updatedTask = taskService.updateTask(id, task);
        ResponseTaskDto responseTaskDto = taskMapper.toResponseDto(updatedTask);

        return ResponseEntity.ok(responseTaskDto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ResponseTaskDto> deleteTask(@PathVariable UUID id) {

        Task deletedTask = taskService.deleteTask(id);
        ResponseTaskDto responseTaskDto = taskMapper.toResponseDto(deletedTask);

        return ResponseEntity.ok(responseTaskDto);
    }
}
