package ru.belov.todolistmanager.mapper;

import org.springframework.stereotype.Component;
import ru.belov.todolistmanager.dto.RequestTaskDto;
import ru.belov.todolistmanager.dto.ResponseTaskDto;
import ru.belov.todolistmanager.model.Task;

@Component
public class TaskMapper {
    public Task toEntity(RequestTaskDto req) {
        return Task.builder()
                .title(req.getTitle())
                .description(req.getDescription())
                .completed(req.isCompleted())
                .build();
    }

    public ResponseTaskDto toResponseDto(Task entity) {
        return ResponseTaskDto.builder()
                .id(entity.getId())
                .title(entity.getTitle())
                .description(entity.getDescription())
                .completed(entity.isCompleted())
                .build();
    }
}
