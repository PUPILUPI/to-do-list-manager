package ru.belov.todolistmanager.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import ru.belov.todolistmanager.model.Task;
import ru.belov.todolistmanager.repository.TaskRepository;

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
}
