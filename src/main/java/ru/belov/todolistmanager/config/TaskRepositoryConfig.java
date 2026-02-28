package ru.belov.todolistmanager.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.belov.todolistmanager.model.Task;
import ru.belov.todolistmanager.repository.StubTaskRepository;
import ru.belov.todolistmanager.repository.TaskRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Конфигурация Spring для репозитория задач.
 * <p>
 * Создает следующие бины:
 * </p>
 * <ul>
 *     <li>{@link TaskRepository} - заглушка {@link StubTaskRepository} с предзаполненными задачами</li>
 *     <li>{@link Map} - кеш задач для быстрого доступа по UUID</li>
 * </ul>
 */
@Configuration
public class TaskRepositoryConfig {
    @Bean
    public TaskRepository<Task> stubTaskRepository() {
        Task firstTask = new Task(
                UUID.fromString("3f3a1a2c-2c2f-4f2a-8e7b-1d2c3b4e5f6a"),
                "Задача 2",
                "Описание задачи 2",
                false);

        Task secondTask = new Task(
                UUID.fromString("3f3a1a2c-2c2f-4f2a-8e7b-1d2c3bbbbbbb"),
                "homeTask 1",
                "Выполнить домашнее задание по Spring",
                false);

        return new StubTaskRepository(List.of(firstTask, secondTask));
    }

    @Bean
    public Map<UUID, Task> taskCache() {
        return new HashMap<>();
    }
}
