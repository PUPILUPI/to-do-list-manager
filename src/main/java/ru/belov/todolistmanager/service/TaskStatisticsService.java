package ru.belov.todolistmanager.service;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import ru.belov.todolistmanager.model.Task;
import ru.belov.todolistmanager.repository.TaskRepository;

/**
 * Сервис для демонстрации работы аннотации {@link Qualifier} вместе с {@link org.springframework.context.annotation.Primary}.
 * <p>
 * Инжектирует два репозитория одновременно:
 * </p>
 * <ul>
 *     <li>{@link #primaryTaskRepository} - основной репозиторий (например, помечен {@link org.springframework.context.annotation.Primary})</li>
 *     <li>{@link #qualifierTaskRepository} - репозиторий, выбранный явно через {@link Qualifier}</li>
 * </ul>
 * <p>
 * После создания бина выводит информацию о том, какой репозиторий заинжектился в каждое поле.
 * </p>
 */
@Slf4j
@Service
public class TaskStatisticsService {
    private final TaskRepository<Task> primaryTaskRepository;
    private final TaskRepository<Task> qualifierTaskRepository;

    @Autowired
    public TaskStatisticsService(TaskRepository<Task> taskRepository,
                                 @Qualifier("stubTaskRepository") TaskRepository<Task> anotherRepository) {
        this.primaryTaskRepository = taskRepository;
        this.qualifierTaskRepository = anotherRepository;
    }

    @PostConstruct
    public void checkInjectedRepositories() {
        log.info("Класс Primary-бина репозитория: {}",
                primaryTaskRepository.getClass().getSimpleName());

        log.info("Класс Qualifier-бина репозитория: {}",
                qualifierTaskRepository.getClass().getSimpleName());
    }
}
