package ru.belov.todolistmanager.mapper;

import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import ru.belov.todolistmanager.dto.TaskCreateDto;
import ru.belov.todolistmanager.dto.TaskResponseDto;
import ru.belov.todolistmanager.dto.TaskUpdateDto;
import ru.belov.todolistmanager.model.Task;

import java.time.LocalDateTime;

@Mapper(componentModel = "spring")
public interface TaskMapper {
    Task toEntity(TaskCreateDto dto);

    Task updateEntity(TaskUpdateDto dto, @MappingTarget Task task);

    TaskResponseDto toResponseDto(Task task);

    @AfterMapping
    default void setDefaults(TaskCreateDto dto, @MappingTarget Task task) {
        task.setCompleted(false);
        task.setCreatedAt(LocalDateTime.now());
    }
}
