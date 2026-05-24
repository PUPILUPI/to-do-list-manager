package ru.belov.todolistmanager.controller;

import jakarta.validation.groups.Default;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import ru.belov.todolistmanager.controller.api.TaskApi;
import ru.belov.todolistmanager.dto.TaskCreateDto;
import ru.belov.todolistmanager.dto.TaskResponseDto;
import ru.belov.todolistmanager.dto.TaskUpdateDto;
import ru.belov.todolistmanager.dto.marker.OnCreate;
import ru.belov.todolistmanager.dto.marker.OnUpdate;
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
public class TaskController implements TaskApi {
    private final TaskService taskService;
    private final TaskMapper taskMapper;

    @GetMapping
    public ResponseEntity<List<TaskResponseDto>> getTasks() {
        return ResponseEntity.ok(taskService.getTasks()
                .stream()
                .map(taskMapper::toResponseDto)
                .toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaskResponseDto> getTaskById(@PathVariable UUID id) {

        TaskResponseDto taskResponseDto = taskMapper.toResponseDto(taskService.findTask(id));

        return ResponseEntity.ok(taskResponseDto);
    }

    @PostMapping
    public ResponseEntity<TaskResponseDto> createTask(@Validated({OnCreate.class, Default.class}) @RequestBody TaskCreateDto dto) {

        Task task = taskMapper.toEntity(dto);
        Task createdTask = taskService.createTask(task);
        TaskResponseDto taskResponseDto = taskMapper.toResponseDto(createdTask);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(taskResponseDto);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TaskResponseDto> updateTask(@PathVariable UUID id,
                                                      @Validated(OnUpdate.class) @RequestBody TaskUpdateDto dto) {

        Task updatedEntity = taskMapper.updateEntity(dto, taskService.findTask(id));
        Task savedEntity = taskService.updateTask(updatedEntity);
        TaskResponseDto taskResponseDto = taskMapper.toResponseDto(savedEntity);

        return ResponseEntity.ok(taskResponseDto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<TaskResponseDto> deleteTask(@PathVariable UUID id) {

        Task deletedEntity = taskService.deleteTask(id);
        TaskResponseDto taskResponseDto = taskMapper.toResponseDto(deletedEntity);

        return ResponseEntity.ok(taskResponseDto);
    }
}
