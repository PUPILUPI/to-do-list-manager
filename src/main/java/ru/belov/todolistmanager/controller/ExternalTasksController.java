package ru.belov.todolistmanager.controller;

import jakarta.validation.groups.Default;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import ru.belov.todolistmanager.dto.CursorPageResponse;
import ru.belov.todolistmanager.dto.TaskCreateDto;
import ru.belov.todolistmanager.dto.TaskResponseDto;
import ru.belov.todolistmanager.dto.UnstableMode;
import ru.belov.todolistmanager.dto.marker.OnCreate;
import ru.belov.todolistmanager.service.TaskService;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/external/v1")
@RequiredArgsConstructor
public class ExternalTasksController {

    private final TaskService taskService;
    @Value("${app.client.external.read-timeout-ms}")
    private final long readClientTimeoutMs;

    @GetMapping("/tasks")
    public ResponseEntity<CursorPageResponse<TaskResponseDto>> getTasks(@RequestParam(required = false)
                                                                        Boolean completed,
                                                                        @RequestParam(required = false)
                                                                        UUID cursor,
                                                                        @RequestParam(defaultValue = "100")
                                                                        int limit) {
        return ResponseEntity.ok(taskService.getTasks(completed, cursor, limit));
    }

    @GetMapping("/tasks/{id}")
    public ResponseEntity<TaskResponseDto> getTaskById(@PathVariable UUID id) {
        return ResponseEntity.ok(taskService.findTask(id));
    }

    @PostMapping("/tasks")
    public ResponseEntity<TaskResponseDto> createTask(@Validated({OnCreate.class, Default.class})
                                                      @RequestBody TaskCreateDto dto) {
        var task = taskService.createTask(dto);
        return ResponseEntity.created(URI.create("/external/v1/tasks/" + task.getId())).body(task);
    }

    @DeleteMapping("/tasks/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable UUID id) {

        taskService.deleteTask(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/unstable")
    @SneakyThrows
    public ResponseEntity<Void> unstable(@RequestParam(required = false) String mode) {
        if (mode == null) {
            return ResponseEntity.ok().build();
        }
        var modeValue = UnstableMode.valueOfCode(mode);
        if (modeValue.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        return switch (modeValue.get()) {
            case TIMEOUT -> {
                Thread.sleep(readClientTimeoutMs * 2);
                yield ResponseEntity.ok().build();
            }
            case INTERNAL_SERVER_ERROR -> ResponseEntity.internalServerError().build();
            case RATE_LIMITER -> ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .header(HttpHeaders.RETRY_AFTER, "3")
                    .build();
            case HTML -> ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .header(HttpHeaders.CONTENT_TYPE, MediaType.TEXT_HTML_VALUE)
                    .build();
        };
    }
}
