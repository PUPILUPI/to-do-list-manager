package ru.belov.todolistmanager.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import ru.belov.todolistmanager.dto.marker.OnUpdate;
import ru.belov.todolistmanager.model.Priority;

import java.time.LocalDate;
import java.util.Set;

@Schema(description = "Запрос на обновление задачи (частичное обновление)")
@Getter
public class TaskUpdateDto {

    @Schema(description = "Новый заголовок задачи", example = "Обновлённый заголовок")
    @Size(min = 3, groups = OnUpdate.class, message = "Минимум 3 символа")
    private String title;

    @Schema(description = "Новое описание задачи", example = "Обновлённое описание задачи")
    @Size(max = 500, groups = OnUpdate.class)
    private String description;

    @Schema(description = "Статус выполнения задачи", example = "true")
    private Boolean completed;

    @Schema(description = "Новый срок выполнения", example = "2026-07-01")
    @FutureOrPresent(groups = OnUpdate.class)
    private LocalDate dueDate;

    @Schema(description = "Приоритет задачи", example = "MEDIUM")
    private Priority priority;

    @Schema(description = "Список тегов (до 5)", example = "[\"work\", \"urgent\"]")
    @Size(max = 5, groups = OnUpdate.class)
    private Set<String> tags;
}
