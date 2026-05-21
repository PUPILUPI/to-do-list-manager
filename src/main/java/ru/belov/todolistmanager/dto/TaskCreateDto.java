package ru.belov.todolistmanager.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import ru.belov.todolistmanager.dto.marker.OnCreate;
import ru.belov.todolistmanager.model.Priority;

import java.time.LocalDate;
import java.util.Set;

@Getter
public class TaskCreateDto {

    @NotBlank(groups = OnCreate.class, message = "Заголовок задачи обязателен")
    @Size(min = 3, max = 100, message = "Заголовок должен быть от 3 до 100 символов")
    private String title;

    @Size(max = 500, message = "Описание не может быть длиннее 500 символов")
    private String description;

    @FutureOrPresent
    private LocalDate dueDate;

    @NotNull(groups = OnCreate.class)
    private Priority priority;

    @Size(max=5)
    private Set<String> tags;
}
