package ru.belov.todolistmanager.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ru.belov.todolistmanager.dto.TaskResponseDto;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class FavoritesService {
    private final TaskService taskService;

    public void addToFavorites(UUID taskId, Set<UUID> favoritesIds) {
        taskService.findTask(taskId);
        favoritesIds.add(taskId);
        log.info("задача добавлена в избранные | id={}", taskId);
    }

    public void deleteFromFavorites(UUID taskId, Set<UUID> favoritesIds) {
        taskService.findTask(taskId);
        favoritesIds.remove(taskId);
        log.info("задача удалена из избранных | id={}", taskId);
    }

    public List<TaskResponseDto> getFavorites(Set<UUID> favoritesIds) {
        return favoritesIds.stream()
                .map(taskService::findTask)
                .toList();
    }
}
