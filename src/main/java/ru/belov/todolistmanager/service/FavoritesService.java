package ru.belov.todolistmanager.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.belov.todolistmanager.dto.TaskResponseDto;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FavoritesService {
    private final TaskService taskService;

    public void addToFavorites(UUID taskId, Set<UUID> favoritesIds) {
        taskService.findTask(taskId);
        favoritesIds.add(taskId);
    }

    public void deleteFromFavorites(UUID taskId, Set<UUID> favoritesIds) {
        taskService.findTask(taskId);
        favoritesIds.remove(taskId);
    }

    public List<TaskResponseDto> getFavorites(Set<UUID> favoritesIds) {
        return favoritesIds.stream()
                .map(taskService::findTask)
                .toList();
    }
}
