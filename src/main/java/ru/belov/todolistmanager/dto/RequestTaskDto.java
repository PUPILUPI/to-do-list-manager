package ru.belov.todolistmanager.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;

@Getter
public class RequestTaskDto {

    @NotBlank(message = "Заголовок задачи обязателен")
    @Size(min = 3, max = 100, message = "Заголовок должен быть от 3 до 100 символов")
    private String title;

    @Size(max = 500, message = "Описание не может быть длиннее 500 символов")
    private String description;

    private boolean completed;
}
