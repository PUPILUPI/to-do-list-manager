package ru.belov.todolistmanager.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import ru.belov.todolistmanager.model.Priority;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

@Schema(description = "Ответ с информацией о задаче")
@Setter
@Getter
@Builder
@EqualsAndHashCode(exclude = {"createdAt"})
public class TaskResponseDto {

    @Schema(description = "Уникальный ID задачи", example = "550e8400-e29b-41d4-a716-446655440000")
    private UUID id;

    @Schema(description = "Заголовок задачи", example = "Купить продукты")
    private String title;

    @Schema(description = "Описание задачи", example = "Купить молоко и хлеб")
    private String description;

    @Schema(description = "Статус выполнения", example = "false")
    private boolean completed;

    @Schema(description = "Дата создания", example = "2026-05-24T10:15:30")
    private LocalDateTime createdAt;

    @Schema(description = "Дедлайн", example = "2026-06-01")
    private LocalDate dueDate;

    @Schema(description = "Приоритет задачи", example = "HIGH")
    private Priority priority;

    @Schema(description = "Теги задачи", example = "[\"home\", \"urgent\"]")
    private Set<String> tags;
}
