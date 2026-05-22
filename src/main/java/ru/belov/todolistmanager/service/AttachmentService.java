package ru.belov.todolistmanager.service;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import ru.belov.todolistmanager.model.TaskAttachment;
import ru.belov.todolistmanager.repository.TaskAttachmentRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AttachmentService {
    private static final String UPLOAD_DIR = "uploads";

    private final TaskAttachmentRepository attachmentRepository;
    private final TaskService taskService;

    @PostConstruct
    private void initStorage() {
        try {
            Files.createDirectories(Paths.get(UPLOAD_DIR));
        } catch (IOException e) {
            throw new RuntimeException("Не удалось создать директорию uploads", e);
        }
    }

    public TaskAttachment storeAttachment(UUID taskId, MultipartFile file) {

        taskService.findTask(taskId);

        String originalFilename = file.getOriginalFilename();
        String extension = "";

        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }

        String storedFileName = UUID.randomUUID() + extension;

        Path filePath = Paths.get(UPLOAD_DIR, storedFileName);
        try {
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new RuntimeException("Ошибка сохранения файла", e);
        }

        TaskAttachment attachment = TaskAttachment.builder()
                .id(UUID.randomUUID())
                .taskId(taskId)
                .fileName(originalFilename)
                .storedFileName(storedFileName)
                .contentType(file.getContentType())
                .size(file.getSize())
                .uploadedAt(LocalDateTime.now())
                .build();

        return attachmentRepository.save(attachment);
    }

    public TaskAttachment getAttachment(UUID attachmentId) {
        return attachmentRepository.findById(attachmentId)
                .orElseThrow(() -> new IllegalArgumentException("Вложение не найдено | id = " + attachmentId));
    }

    public Resource loadAsResource(UUID attachmentId) {

        TaskAttachment attachment = getAttachment(attachmentId);

        Path filePath = Paths.get(UPLOAD_DIR, attachment.getStoredFileName());

        Resource resource = new FileSystemResource(filePath);

        if (!resource.exists() || !resource.isReadable()) {
            throw new RuntimeException("Файл не найден или недоступен");
        }

        return resource;
    }

    public void deleteAttachment(UUID attachmentId) {

        TaskAttachment attachment = getAttachment(attachmentId);

        Path filePath = Paths.get(UPLOAD_DIR, attachment.getStoredFileName());

        try {
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            throw new RuntimeException("Ошибка удаления файла", e);
        }

        attachmentRepository.deleteById(attachmentId);
    }

    public List<TaskAttachment> getAttachmentsByTaskId(UUID taskId) {
        return attachmentRepository.findByTaskId(taskId);
    }
}
