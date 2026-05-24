package ru.belov.todolistmanager.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import ru.belov.todolistmanager.dto.marker.OnCreate;
import ru.belov.todolistmanager.model.Priority;

import java.time.LocalDate;
import java.util.Set;

@Schema(description = "Запрос на создание задачи")
@Getter
@Setter
public class TaskCreateDto {

    @Schema(description = "Заголовок задачи", example = "Купить продукты")
    @NotBlank(groups = OnCreate.class, message = "Заголовок задачи обязателен")
    @Size(min = 3, max = 100, message = "Заголовок должен быть от 3 до 100 символов")
    private String title;

    @Schema(description = "Описание задачи", example = "Купить молоко, хлеб и яйца")
    @Size(max = 500, message = "Описание не может быть длиннее 500 символов")
    private String description;

    @Schema(description = "Срок выполнения задачи", example = "2026-06-01")
    @FutureOrPresent
    private LocalDate dueDate;

    @Schema(description = "Приоритет задачи", example = "HIGH")
    @NotNull(groups = OnCreate.class)
    private Priority priority;

    @Schema(description = "Теги задачи (максимум 5)", example = "[\"home\", \"shopping\"]")
    @Size(max = 5)
    private Set<String> tags;
}
