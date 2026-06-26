package ru.belov.todolistmanager.controller;

import jakarta.validation.constraints.Min;
import jakarta.validation.groups.Default;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import ru.belov.todolistmanager.controller.api.TaskApi;
import ru.belov.todolistmanager.dto.*;
import ru.belov.todolistmanager.dto.marker.OnCreate;
import ru.belov.todolistmanager.dto.marker.OnUpdate;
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

    @GetMapping
    public ResponseEntity<CursorPageResponse<TaskResponseDto>> getTasks(
            @RequestParam(required = false) UUID cursor,
            @RequestParam(defaultValue = "100") int limit
    ) {
        return ResponseEntity.ok(taskService.getTasks(null, cursor, limit));
    }

    @GetMapping("/with-attachments")
    @Validated
    public ResponseEntity<CursorPageResponse<TaskWithAttachmentResponseDto>> getTasksWithAttachments(
            @RequestParam(required = false) UUID cursor,
            @RequestParam(defaultValue = "100") @Min(1) int limit
    ) {
        return ResponseEntity.ok(taskService.getTasksWithAttachments(cursor, limit));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaskResponseDto> getTaskById(@PathVariable UUID id) {
        return ResponseEntity.ok(taskService.findTask(id));
    }

    @PostMapping
    public ResponseEntity<TaskResponseDto> createTask(@Validated({OnCreate.class, Default.class}) @RequestBody TaskCreateDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(taskService.createTask(dto));
    }

    @PostMapping("/bulk-complete")
    public ResponseEntity<String> bulkCompleteTasks(@RequestBody List<UUID> ids) {

        taskService.bulkCompleteTasks(ids);
        return ResponseEntity.ok("Статусы задач переведены в \"исполнено\"");
    }

    @PutMapping("/{id}")
    public ResponseEntity<TaskResponseDto> updateTask(@PathVariable UUID id,
                                                      @Validated(OnUpdate.class) @RequestBody TaskUpdateDto dto) {

        TaskResponseDto updatedResponseDto = taskService.updateTask(id, dto);
        return ResponseEntity.ok(updatedResponseDto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable UUID id) {

        taskService.deleteTask(id);
        return ResponseEntity.noContent().build();
    }
}
