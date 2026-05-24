package ru.belov.todolistmanager.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.Map;

@Schema(description = "Стандартный формат ошибки API")
@Getter
@Builder
public class ErrorResponse {

    @Schema(description = "Время возникновения ошибки", example = "2026-05-24T12:00:00Z")
    private Instant timestamp;

    @Schema(description = "HTTP статус код", example = "400")
    private int status;

    @Schema(description = "Краткое описание ошибки", example = "Bad Request")
    private String error;

    @Schema(description = "Детальное сообщение ошибки", example = "Validation failed")
    private String message;

    @Schema(description = "Путь запроса", example = "/api/v1/tasks")
    private String path;

    @Schema(description = "Дополнительные детали ошибки")
    private Map<String, Object> details;
}
