package ru.belov.todolistmanager.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.belov.todolistmanager.dto.TaskPriorityStatsDto;
import ru.belov.todolistmanager.service.TaskStatisticsJdbcService;

import java.util.List;

@RestController
@RequestMapping("/api/statistic/tasks")
@RequiredArgsConstructor
public class TaskStatisticController {

    private final TaskStatisticsJdbcService taskStatisticsService;

    @GetMapping("/count-by-priority")
    public ResponseEntity<List<TaskPriorityStatsDto>> getTasksCountByPriority() {
        return ResponseEntity.ok(taskStatisticsService.getTasksCountByPriority());
    }
}
