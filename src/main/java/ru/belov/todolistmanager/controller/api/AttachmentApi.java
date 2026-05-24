package ru.belov.todolistmanager.controller.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;
import ru.belov.todolistmanager.dto.TaskAttachmentResponseDto;

import java.util.List;
import java.util.UUID;

@Tag(
        name = "Attachments",
        description = "Загрузка, скачивание и управление файлами, прикреплёнными к задачам"
)
public interface AttachmentApi {

    @Operation(
            summary = "Загрузить файл к задаче",
            description = """
                    Принимает файл (multipart/form-data) и сохраняет его для указанной задачи.
                    Возвращает метаданные загруженного файла.
                    """
    )
    @ApiResponse(
            responseCode = "201",
            description = "Файл успешно загружен",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = TaskAttachmentResponseDto.class)
            )
    )
    ResponseEntity<TaskAttachmentResponseDto> upload(
            @Parameter(description = "ID задачи", required = true)
            UUID taskId,

            @Parameter(description = "Файл для загрузки", required = true)
            MultipartFile file
    );

    @Operation(
            summary = "Скачать файл",
            description = """
                    Возвращает файл по ID вложения.
                    Ответ содержит бинарные данные и заголовок Content-Disposition.
                    """
    )
    @ApiResponse(
            responseCode = "200",
            description = "Файл успешно загружен",
            content = @Content(mediaType = "application/octet-stream")
    )
    ResponseEntity<Resource> download(
            @Parameter(description = "ID вложения", required = true)
            UUID attachmentId
    );

    @Operation(
            summary = "Удалить файл",
            description = "Удаляет вложение по его ID"
    )
    @ApiResponse(
            responseCode = "204",
            description = "Файл успешно удалён"
    )
   ResponseEntity<Void> delete(
            @Parameter(description = "ID вложения", required = true)
            UUID attachmentId
    );

    @Operation(
            summary = "Получить все вложения задачи",
            description = "Возвращает список всех файлов, прикреплённых к задаче"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Список вложений задачи",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = TaskAttachmentResponseDto.class)
            )
    )
    ResponseEntity<List<TaskAttachmentResponseDto>> getAllByTask(
            @Parameter(description = "ID задачи", required = true)
            UUID taskId
    );
}
