package ru.belov.todolistmanager.controller.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestParam;
import ru.belov.todolistmanager.dto.*;

import java.util.List;
import java.util.UUID;

@Tag(name = "Tasks", description = "Операции для управления задачами")
public interface TaskApi {

    @Operation(
            summary = "Получить список задач (cursor pagination)",
            description = "Возвращает список задач с постраничной загрузкой по cursor (UUID последней задачи предыдущей страницы)"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Список задач успешно получен"
    )
    ResponseEntity<CursorPageResponse<TaskResponseDto>> getTasks(
            @Parameter(description = "UUID курсора (id последней задачи предыдущей страницы)")
            @RequestParam(required = false) UUID cursor,

            @Parameter(description = "Количество элементов на страницу")
            @RequestParam(defaultValue = "100") int limit
    );

    @Operation(
            summary = "Получить список задач с вложениями (cursor pagination)",
            description = "Возвращает список задач вместе с вложениями с постраничной загрузкой по cursor (UUID последней задачи предыдущей страницы)"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Список задач с вложениями успешно получен"
    )
    ResponseEntity<CursorPageResponse<TaskWithAttachmentResponseDto>> getTasksWithAttachments(
            @Parameter(description = "UUID курсора (id последней задачи предыдущей страницы)")
            @RequestParam(required = false) UUID cursor,

            @Parameter(description = "Количество элементов на страницу")
            @RequestParam(defaultValue = "100") int limit
    );

    @Operation(
            summary = "Получить задачу по ID",
            description = "Возвращает задачу по её уникальному идентификатору"
    )
    @ApiResponse(responseCode = "200", description = "Задача найдена")
    @ApiResponse(
            responseCode = "404",
            description = "Задача не найдена",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ErrorResponse.class)
            )
    )
    ResponseEntity<TaskResponseDto> getTaskById(
            @Parameter(description = "UUID задачи", required = true)
            UUID id
    );

    @Operation(
            summary = "Создать задачу",
            description = "Создаёт новую задачу"
    )
    @ApiResponse(
            responseCode = "201",
            description = "Задача успешно создана",
            content = @Content(schema = @Schema(implementation = TaskResponseDto.class))
    )
    ResponseEntity<TaskResponseDto> createTask(TaskCreateDto dto);

    @Operation(
            summary = "Обновить задачу",
            description = "Обновляет существующую задачу по ID"
    )
    @ApiResponse(responseCode = "200", description = "Задача успешно обновлена")
    @ApiResponse(
            responseCode = "404",
            description = "Задача не найдена",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ErrorResponse.class)
            )
    )
    ResponseEntity<TaskResponseDto> updateTask(UUID id, TaskUpdateDto dto);

    @Operation(
            summary = "Удалить задачу",
            description = "Удаляет задачу по ID и возвращает удалённую сущность"
    )
    @ApiResponse(responseCode = "200", description = "Задача успешно удалена")
    @ApiResponse(
            responseCode = "404",
            description = "Задача не найдена",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ErrorResponse.class)
            )
    )
    ResponseEntity<Void> deleteTask(UUID id);
}
