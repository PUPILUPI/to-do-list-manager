package ru.belov.todolistmanager.service;

import jakarta.annotation.Nullable;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import ru.belov.todolistmanager.bean.PrototypeScopedBean;
import ru.belov.todolistmanager.dto.*;
import ru.belov.todolistmanager.exception.TaskNotFoundException;
import ru.belov.todolistmanager.mapper.TaskMapper;
import ru.belov.todolistmanager.model.Task;
import ru.belov.todolistmanager.repository.TaskRepository;

import java.awt.print.Pageable;
import java.beans.Transient;
import java.util.List;
import java.util.Random;
import java.util.UUID;

/**
 * Сервис для управления задачами {@link Task}.
 * <p>
 * Обеспечивает бизнес-логику CRUD операций и работу с кешем задач.
 * Использует {@link TaskRepository} для хранения и извлечения задач,
 * а также демонстрирует работу прототипного бина {@link PrototypeScopedBean}.
 * </p>
 * <p>
 * Демонстрирует работу:
 * </p>
 * <ul>
 *     <li>{@link PostConstruct} - метод {@link #initCache()} инициализирует кеш с первой задачей из репозитория</li>
 *     <li>{@link PreDestroy} - метод {@link #clearCache()} очищает кеш перед уничтожением бина</li>
 *     <li>все это вместе с использованием {@link ru.belov.todolistmanager.aspect.LoggingAspect}</li>
 *     <li> {@link Value} - для забора параметров из application.yaml</li>
 * </ul>
 */
@Slf4j
@Service
@Validated
public class TaskService {
    private final String appName;
    private final TaskRepository taskRepository;
    private final ObjectProvider<PrototypeScopedBean> prototypeProvider;
    private final TaskMapper taskMapper;
    private final AttachmentService attachmentService;

    @Autowired
    public TaskService(
            @Value("${app.name}") String appName,
            TaskRepository taskRepository,
            ObjectProvider<PrototypeScopedBean> prototypeProvider,
            TaskMapper taskMapper, AttachmentService attachmentService) {
        this.appName = appName;
        this.taskRepository = taskRepository;
        this.prototypeProvider = prototypeProvider;
        this.taskMapper = taskMapper;
        this.attachmentService = attachmentService;
    }

    @PostConstruct
    public void initCache() {
        log.warn("Выполнение метода PostConstruct");
    }

    public TaskResponseDto findTask(UUID id) {
        return taskMapper.toResponseDto(findTaskById(id));
    }


    public TaskResponseDto createTask(TaskCreateDto dto) {

        PrototypeScopedBean prototypeBean = prototypeProvider.getObject();
        UUID uuid = prototypeBean.getId();

        log.info("Создание задачи | id = {}", uuid.toString());
        Task newTask = taskMapper.toEntity(dto);
        newTask.setId(uuid);
        Task createdTask = taskRepository.save(newTask);

        return taskMapper.toResponseDto(createdTask);
    }

    public TaskResponseDto updateTask(UUID taskId, @Valid TaskUpdateDto dto) {

        log.info("Обновление задачи | id = {}", taskId);

        Task updatedEntity = taskMapper.updateEntity(dto, findTaskById(taskId));
        Task savedEntity = taskRepository.save(updatedEntity);

        return taskMapper.toResponseDto(savedEntity);
    }

    @Transactional(readOnly = true)
    public CursorPageResponse<TaskResponseDto> getTasks(@Nullable UUID cursor, int limit) {

        UUID nextCursor = null;
        List<Task> tasks;
        int listSize = limit + 1;

        if (cursor == null) {
            tasks = taskRepository.findAllByOrderById(PageRequest.of(0, listSize));
        } else {
            tasks = taskRepository.findByIdGreaterThanOrderById(cursor, PageRequest.of(0, listSize));
        }

        boolean hasNext = tasks.size() > limit;

        if (hasNext) {
            tasks = tasks.subList(0, limit);
        }

        List<TaskResponseDto> items = tasks.stream()
                .map(taskMapper::toResponseDto)
                .toList();

        if (hasNext && !items.isEmpty()) {
            nextCursor = items.getLast().getId();
        }

        return CursorPageResponse.<TaskResponseDto>builder()
                .items(items)
                .nextCursor(nextCursor)
                .hasNext(hasNext)
                .build();
    }

    @Transactional(readOnly = true)
    public CursorPageResponse<TaskWithAttachmentResponseDto> getTasksWithAttachments(@Nullable UUID cursor, int limit) {

        UUID nextCursor = null;
        List<Task> tasks;
        int listSize = limit + 1;

        if (cursor == null) {
            tasks = taskRepository.findTaskWithAttachments(PageRequest.of(0, listSize));
        } else {
            tasks = taskRepository.findTaskWithAttachmentsWithCursor(cursor, PageRequest.of(0, listSize));
        }

        boolean hasNext = tasks.size() > limit;

        if (hasNext) {
            tasks = tasks.subList(0, limit);
        }

        List<TaskWithAttachmentResponseDto> items = tasks.stream()
                .map(taskMapper::toResponseDtoWithAttachments)
                .toList();

        if (hasNext && !items.isEmpty()) {
            nextCursor = items.getLast().getId();
        }

        return CursorPageResponse.<TaskWithAttachmentResponseDto>builder()
                .items(items)
                .nextCursor(nextCursor)
                .hasNext(hasNext)
                .build();
    }

    public void deleteTask(UUID id) {
        log.info("Удаление задачи | id = {}", id);

        log.debug("Поиск задачи для удаления | id = {}", id);

        Task task = findTaskById(id);
        taskRepository.delete(task);
        task.getAttachments().forEach(attachmentService::deleteAttachmentFile);
    }

    @Transactional(
            propagation = Propagation.REQUIRED,
            isolation = Isolation.READ_COMMITTED,
            timeout = 30,
            readOnly = false,
            rollbackFor = Exception.class
    )
    public void bulkCompleteTasks(List<UUID> ids) {

        List<UUID> uniqIds = ids.stream().distinct().toList();
        int updatedRowsQty = taskRepository.updateTasksByIds(uniqIds);

        if (updatedRowsQty != uniqIds.size()) {
            throw new TaskNotFoundException("При обновлении не были найдены все задачи. Повторите попытку");
        }
    }

    @PreDestroy
    public void clearCache() {
        Random random = new Random();
        log.warn("Всего будет удалено {} задач после @PreDestroy", random.nextInt(10));
    }

    private Task findTaskById(UUID taskId) {
        log.info("Поиска задачи | id = {}", taskId);
        return taskRepository.findById(taskId)
                .orElseThrow(() -> new TaskNotFoundException("Задача не найдена | id = " + taskId));
    }
}
