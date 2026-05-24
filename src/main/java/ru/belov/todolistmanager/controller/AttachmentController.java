package ru.belov.todolistmanager.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ru.belov.todolistmanager.controller.api.AttachmentApi;
import ru.belov.todolistmanager.dto.TaskAttachmentResponseDto;
import ru.belov.todolistmanager.mapper.TaskAttachmentMapper;
import ru.belov.todolistmanager.model.TaskAttachment;
import ru.belov.todolistmanager.service.AttachmentService;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AttachmentController implements AttachmentApi {

    private final AttachmentService attachmentService;
    private final TaskAttachmentMapper attachmentMapper;

    @PostMapping("/tasks/{taskId}/attachments")
    public ResponseEntity<TaskAttachmentResponseDto> upload(
            @PathVariable UUID taskId,
            @RequestParam("file") MultipartFile file
    ) {
        TaskAttachment attachment = attachmentService.storeAttachment(taskId, file);
        TaskAttachmentResponseDto responseDto = attachmentMapper.toResponseDto(attachment);
        URI location = URI.create("/api/attachments/" + attachment.getId());

        return ResponseEntity.created(location).body(responseDto);
    }

    @GetMapping("/attachments/{attachmentId}")
    public ResponseEntity<Resource> download(@PathVariable UUID attachmentId) {

        TaskAttachment attachment = attachmentService.getAttachment(attachmentId);
        Resource resource = attachmentService.loadAsResource(attachmentId);

        String encodedFilename = URLEncoder.encode(
                attachment.getFileName(),
                StandardCharsets.UTF_8
        ).replace("+", "%20");

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(
                        attachment.getContentType() != null
                                ? attachment.getContentType()
                                : MediaType.APPLICATION_OCTET_STREAM_VALUE
                ))
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename*=UTF-8''" + encodedFilename
                )
                .body(resource);
    }

    @DeleteMapping("/attachments/{attachmentId}")
    public ResponseEntity<Void> delete(@PathVariable UUID attachmentId) {
        attachmentService.deleteAttachment(attachmentId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/tasks/{taskId}/attachments")
    public ResponseEntity<List<TaskAttachmentResponseDto>> getAllByTask(@PathVariable UUID taskId) {
        List<TaskAttachmentResponseDto> responseDtos = attachmentService.getAttachmentsByTaskId(taskId)
                .stream()
                .map(attachmentMapper::toResponseDto)
                .toList();

        return ResponseEntity.ok(responseDtos);
    }
}