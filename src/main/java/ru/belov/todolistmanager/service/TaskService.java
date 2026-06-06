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
import ru.belov.todolistmanager.dto.TaskResponseDto;
import ru.belov.todolistmanager.dto.TaskUpdateDto;
import ru.belov.todolistmanager.exception.TaskNotFoundException;
import ru.belov.todolistmanager.mapper.TaskMapper;
import ru.belov.todolistmanager.model.Task;
import ru.belov.todolistmanager.repository.TaskRepository;

import java.util.List;
import java.util.Map;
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
    private final TaskRepository<Task> taskRepository;
    private final ObjectProvider<PrototypeScopedBean> prototypeProvider;
    private final TaskMapper taskMapper;
    private final Map<UUID, Task> taskCache;

    @Autowired
    public TaskService(
            @Value("${app.name}") String appName,
            TaskRepository<Task> taskRepository,
            ObjectProvider<PrototypeScopedBean> prototypeProvider,
            TaskMapper taskMapper,
            Map<UUID, Task> taskCache) {
        this.appName = appName;
        this.taskRepository = taskRepository;
        this.prototypeProvider = prototypeProvider;
        this.taskCache = taskCache;
        this.taskMapper = taskMapper;
    }

    @PostConstruct
    public void initCache() {
        log.warn("Выполнение метода PostConstruct");

        Task task = taskRepository.findAll().getFirst();
        taskCache.put(task.getId(), task);
    }

    public Task findTask(UUID id) {
        log.info("Поиска задачи | id = {}", id);
        return taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException("Задача не найдена | id = " + id));
    }


    public Task createTask(Task task) {
        PrototypeScopedBean prototypeBean = prototypeProvider.getObject();
        UUID uuid = prototypeBean.getId();

        log.info("Создание задачи | id = {}", uuid.toString());

        task.setId(uuid);

        return taskRepository.save(task);
    }

    public TaskResponseDto updateTask(UUID taskId, @Valid TaskUpdateDto dto) {

        log.info("Обновление задачи | id = {}", taskId);

        Task updatedEntity = taskMapper.updateEntity(dto, findTask(taskId));
        Task savedEntity = taskRepository.update(updatedEntity);

        return taskMapper.toResponseDto(savedEntity);
    }

    public List<Task> getTasks() {
        log.info("Получение списка задач");
        return taskRepository.findAll();
    }

    public void deleteTask(UUID id) {
        log.info("Удаление задачи | id = {}", id);

        log.debug("Поиск задачи для удаления | id = {}", id);

        Task deletedTask = taskRepository.deleteById(id);
        if (deletedTask == null) throw new TaskNotFoundException("Задача не найдена | id = " + id);
    }

    @PreDestroy
    public void clearCache() {
        log.warn("Всего будет удалено {} задач после @PreDestroy", taskCache.size());
        taskCache.clear();
    }
}
