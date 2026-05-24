package ru.belov.todolistmanager.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.UUID;

@Schema(description = "Информация о прикреплённом файле к задаче")
@Builder
public record TaskAttachmentResponseDto(

        @Schema(description = "ID Вложения", example = "550e8400-e29b-41d4-a716-446655440000")
        UUID id,

        @Schema(description = "Имя файла", example = "document.pdf")
        String fileName,

        @Schema(description = "Размер файла в байтах", example = "204800")
        long size,

        @Schema(description = "Дата и время загрузки", example = "2026-05-24T14:30:00")
        LocalDateTime uploadedAt
) {}
