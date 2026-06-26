package ru.belov.todolistmanager.mapper;

import org.mapstruct.*;
import ru.belov.todolistmanager.dto.TaskCreateDto;
import ru.belov.todolistmanager.dto.TaskResponseDto;
import ru.belov.todolistmanager.dto.TaskUpdateDto;
import ru.belov.todolistmanager.dto.TaskWithAttachmentResponseDto;
import ru.belov.todolistmanager.model.Task;

@Mapper(componentModel = "spring")
public interface TaskMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "completed", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "attachments", ignore = true)
    Task toEntity(TaskCreateDto dto);

    TaskCreateDto toCreateDto(Task task);

    @Mapping(target = "attachments", ignore = true)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    Task updateEntity(TaskUpdateDto dto, @MappingTarget Task task);

    TaskResponseDto toResponseDto(Task task);

    @Mapping(target = "attachments", ignore = true)
    Task toEntity(TaskResponseDto dto);

    @Mapping(target = "attachments", source = "attachments")
    TaskWithAttachmentResponseDto toResponseDtoWithAttachments(Task task);

    @AfterMapping
    default void setDefaults(TaskCreateDto dto, @MappingTarget Task task) {
        task.setCompleted(false);
    }
}
