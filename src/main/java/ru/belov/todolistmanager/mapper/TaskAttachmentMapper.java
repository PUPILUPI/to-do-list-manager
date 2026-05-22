package ru.belov.todolistmanager.mapper;

import org.mapstruct.Mapper;
import ru.belov.todolistmanager.dto.TaskAttachmentResponseDto;
import ru.belov.todolistmanager.model.TaskAttachment;

@Mapper(componentModel = "spring")
public interface TaskAttachmentMapper {
    TaskAttachmentResponseDto toResponseDto(TaskAttachment taskAttachment);
}
