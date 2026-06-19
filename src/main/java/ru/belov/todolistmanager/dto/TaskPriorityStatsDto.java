package ru.belov.todolistmanager.dto;

import lombok.Builder;
import lombok.Getter;
import ru.belov.todolistmanager.model.Priority;

@Builder
@Getter
public class TaskPriorityStatsDto {
    private Priority priority;
    private Long count;
}
