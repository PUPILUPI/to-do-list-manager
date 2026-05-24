package ru.belov.todolistmanager.controller.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import ru.belov.todolistmanager.dto.TaskResponseDto;

import java.util.List;
import java.util.UUID;

@Tag(
        name = "Favorites",
        description = "Управление избранными задачами (хранение в HttpSession)"
)
public interface FavoritesApi {

    @Operation(
            summary = "Добавить задачу в избранное",
            description = """
                    Добавляет задачу в список избранных.
                    Данные сохраняются в HttpSession пользователя.
                    """
    )
    @ApiResponse(
            responseCode = "200",
            description = "Задача успешно добавлена в избранное",
            content = @Content(
                    mediaType = "text/plain",
                    schema = @Schema(example = "Задача <taskId> успешно добавлена в избранное")
            )
    )
    ResponseEntity<String> addToFavorites(
            @Parameter(description = "ID задачи", required = true)
            UUID taskId,
            HttpSession httpSession
    );

    @Operation(
            summary = "Удалить задачу из избранного",
            description = """
                    Удаляет задачу из списка избранных, хранящегося в HttpSession.
                    """
    )
    @ApiResponse(
            responseCode = "204",
            description = "Задача успешно удалена из избранного"
    )
    ResponseEntity<Void> deleteFromFavorites(
            @Parameter(description = "ID задачи", required = true)
            UUID taskId,
            HttpSession httpSession
    );

    @Operation(
            summary = "Получить избранные задачи",
            description = """
                    Возвращает список задач, сохранённых в избранном пользователя.
                    Данные берутся из HttpSession.
                    """
    )
    @ApiResponse(
            responseCode = "200",
            description = "Список избранных задач",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = TaskResponseDto.class)
            )
    )
    ResponseEntity<List<TaskResponseDto>> getFavorites(HttpSession httpSession);
}
