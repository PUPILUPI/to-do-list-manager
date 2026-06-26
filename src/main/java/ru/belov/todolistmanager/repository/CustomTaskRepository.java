package ru.belov.todolistmanager.repository;

import ru.belov.todolistmanager.model.Task;
import ru.belov.todolistmanager.model.TaskQuery;

import java.util.List;

public interface CustomTaskRepository {

    List<Task> findAllByQuery(TaskQuery query);
}
