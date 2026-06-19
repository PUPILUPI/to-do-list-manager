package ru.belov.todolistmanager.service;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import ru.belov.todolistmanager.bean.PrototypeScopedBean;
import ru.belov.todolistmanager.dto.TaskCreateDto;
import ru.belov.todolistmanager.dto.TaskResponseDto;
import ru.belov.todolistmanager.dto.TaskUpdateDto;
import ru.belov.todolistmanager.exception.TaskNotFoundException;
import ru.belov.todolistmanager.mapper.TaskMapper;
import ru.belov.todolistmanager.model.Task;
import ru.belov.todolistmanager.repository.TaskRepository;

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

    public List<TaskResponseDto> getTasks() {
        log.info("Получение списка задач");
        return taskRepository.findAll().stream()
                .map(taskMapper::toResponseDto)
                .toList();
    }

    public void deleteTask(UUID id) {
        log.info("Удаление задачи | id = {}", id);

        log.debug("Поиск задачи для удаления | id = {}", id);

        Task task = findTaskById(id);
        task.getAttachments().forEach(attachmentService::deleteAttachmentFile);
        taskRepository.deleteById(id);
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
