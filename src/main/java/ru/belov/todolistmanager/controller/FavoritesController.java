package ru.belov.todolistmanager.controller;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.belov.todolistmanager.controller.api.FavoritesApi;
import ru.belov.todolistmanager.dto.TaskResponseDto;
import ru.belov.todolistmanager.mapper.TaskMapper;
import ru.belov.todolistmanager.service.FavoritesService;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/favorites")
@RequiredArgsConstructor
public class FavoritesController implements FavoritesApi {

    private final FavoritesService favoritesService;
    private final TaskMapper taskMapper;

    private static final String FAVORITES_TASKS_IDS_ATTRIBUTE_COOKIE_NAME = "favoriteTaskIds";


    @PostMapping("/{taskId}")
    public ResponseEntity<String> addToFavorites(@PathVariable UUID taskId, HttpSession httpSession) {

        Set<UUID> favoritesIds = getFavoritesFromSession(httpSession);
        favoritesService.addToFavorites(taskId, favoritesIds);

        return ResponseEntity.ok(String.format("Задача %s успешно добавлена в избранное", taskId));
    }

    @DeleteMapping("/{taskId}")
    public ResponseEntity<Void> deleteFromFavorites(@PathVariable UUID taskId, HttpSession httpSession) {

        Set<UUID> favoritesIds = getFavoritesFromSession(httpSession);
        favoritesService.deleteFromFavorites(taskId, favoritesIds);

        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<List<TaskResponseDto>> getFavorites(HttpSession httpSession) {

        Set<UUID> favoritesIds = getFavoritesFromSession(httpSession);
        List<TaskResponseDto> favoritesDto = favoritesService.getFavorites(favoritesIds).stream()
                .map(taskMapper::toResponseDto)
                .toList();

        return ResponseEntity.ok(favoritesDto);
    }

    @SuppressWarnings("unchecked")
    private Set<UUID> getFavoritesFromSession(HttpSession httpSession) {

        Object favorites = httpSession.getAttribute(FAVORITES_TASKS_IDS_ATTRIBUTE_COOKIE_NAME);

        if (favorites == null) {
            Set<UUID> set = new HashSet<>();
            httpSession.setAttribute(FAVORITES_TASKS_IDS_ATTRIBUTE_COOKIE_NAME, set);
            return set;
        }

        return (Set<UUID>) favorites;
    }
}
