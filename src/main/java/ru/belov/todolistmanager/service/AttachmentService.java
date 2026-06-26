package ru.belov.todolistmanager.service;

import com.github.f4b6a3.uuid.UuidCreator;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import ru.belov.todolistmanager.dto.TaskAttachmentResponseDto;
import ru.belov.todolistmanager.exception.AttachmentNotFoundException;
import ru.belov.todolistmanager.exception.StorageFileNotFoundException;
import ru.belov.todolistmanager.exception.TaskNotFoundException;
import ru.belov.todolistmanager.mapper.TaskAttachmentMapper;
import ru.belov.todolistmanager.model.Task;
import ru.belov.todolistmanager.model.TaskAttachment;
import ru.belov.todolistmanager.repository.TaskAttachmentRepository;
import ru.belov.todolistmanager.repository.TaskRepository;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AttachmentService {
    private static final String UPLOAD_DIR = "uploads";

    private final TaskAttachmentRepository attachmentRepository;
    private final TaskRepository taskRepository;
    private final TaskAttachmentMapper attachmentMapper;
    private final TaskAttachmentMapper taskAttachmentMapper;

    @PostConstruct
    private void initStorage() {
        try {
            Files.createDirectories(Paths.get(UPLOAD_DIR));
            log.info("создана директория uploads");
        } catch (IOException e) {
            throw new RuntimeException("Не удалось создать директорию uploads", e);
        }
    }

    public TaskAttachmentResponseDto storeAttachment(UUID taskId, MultipartFile file) {

        Task task = findTaskById(taskId);

        String originalFilename = file.getOriginalFilename();
        String extension = "";

        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }

        String storedFileName = UuidCreator.getTimeOrderedEpoch() + extension;

        Path filePath = Paths.get(UPLOAD_DIR, storedFileName);

        try (InputStream inputStream = file.getInputStream()) {
            Files.copy(inputStream, filePath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new RuntimeException("Ошибка сохранения файла", e);
        }

        TaskAttachment attachment = TaskAttachment.builder()
                .id(UuidCreator.getTimeOrderedEpoch())
                .task(task)
                .fileName(originalFilename)
                .storedFileName(storedFileName)
                .contentType(file.getContentType())
                .size(file.getSize())
                .uploadedAt(LocalDateTime.now())
                .build();
        TaskAttachment taskAttachmentEntity = attachmentRepository.save(attachment);
        log.info("сохранен файл для задачи | taskId={}, attachmentId={}", taskId, taskAttachmentEntity.getId());
        return attachmentMapper.toResponseDto(taskAttachmentEntity);
    }

    public TaskAttachment getAttachment(UUID attachmentId) {
        return attachmentRepository.findById(attachmentId)
                .orElseThrow(() -> new AttachmentNotFoundException("Вложение не найдено | id = " + attachmentId));
    }

    public Resource loadAsResource(UUID attachmentId) {

        TaskAttachment attachment = getAttachment(attachmentId);

        Path filePath = Paths.get(UPLOAD_DIR, attachment.getStoredFileName());

        Resource resource = new FileSystemResource(filePath);

        if (!resource.exists() || !resource.isReadable()) {
            throw new StorageFileNotFoundException("Файл " + attachment.getStoredFileName() + " недоступен или поврежден");
        }

        return resource;
    }

    public void deleteAttachment(UUID attachmentId) {

        TaskAttachment attachment = getAttachment(attachmentId);

        attachmentRepository.deleteById(attachmentId);
        deleteAttachmentFile(attachment);
        log.info("файл удален | id={}", attachmentId);
    }

    public void deleteAttachmentFile(TaskAttachment attachment) {

        Path filePath = Paths.get(UPLOAD_DIR, attachment.getStoredFileName());

        try {
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            throw new RuntimeException("Ошибка удаления файла", e);
        }
        log.info("файл удален | id={}", attachment.getId());
    }

    public List<TaskAttachmentResponseDto> getAttachmentsByTaskId(UUID taskId) {
        findTaskById(taskId);
        return attachmentRepository.findByTaskId(taskId).stream()
                .map(taskAttachmentMapper::toResponseDto)
                .toList();
    }

    private Task findTaskById(UUID taskId) {
        return taskRepository.findById(taskId)
                .orElseThrow(() -> new TaskNotFoundException("Задача не найдена | id = " + taskId));
    }
}
