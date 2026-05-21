package ru.belov.todolistmanager.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import ru.belov.todolistmanager.dto.marker.OnUpdate;
import ru.belov.todolistmanager.model.Priority;

import java.time.LocalDate;
import java.util.Set;

@Getter
public class TaskUpdateDto {
    @Size(min = 3, groups = OnUpdate.class)
    private String title;

    @Size(max = 500, groups = OnUpdate.class)
    private String description;

    private Boolean completed;

    @FutureOrPresent(groups = OnUpdate.class)
    private LocalDate dueDate;

    private Priority priority;

    @Size(max=5, groups = OnUpdate.class)
    private Set<String> tags;
}
