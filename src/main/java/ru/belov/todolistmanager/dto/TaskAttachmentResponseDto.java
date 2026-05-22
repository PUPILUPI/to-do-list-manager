package ru.belov.todolistmanager.dto;

import lombok.Builder;

import java.time.LocalDateTime;
import java.util.UUID;

@Builder
public record TaskAttachmentResponseDto(
        UUID id,
        String fileName,
        long size,
        LocalDateTime uploadedAt) {}
