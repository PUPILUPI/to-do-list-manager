package ru.belov.todolistmanager.controller.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseEntity;
import ru.belov.todolistmanager.model.ViewPreference;

@Tag(
        name = "Preferences",
        description = "Управление пользовательскими настройками отображения (через cookies)"
)
public interface PreferenceApi {

    @Operation(
            summary = "Получить предпочтение отображения",
            description = """
                    Читает cookie 'viewPreference' и возвращает текущее значение режима отображения.
                    Если cookie отсутствует — используется значение по умолчанию 'compact'.
                    """
    )
    @ApiResponse(
            responseCode = "200",
            description = "Текущее предпочтение отображения",
            content = @Content(
                    mediaType = "text/plain",
                    schema = @Schema(
                            type = "string",
                            example = "compact"
                    )
            )
    )
    ResponseEntity<String> getViewPreference(
            @Parameter(
                    description = "Cookie с предпочтением отображения",
                    schema = @Schema(implementation = ViewPreference.class)
            )
            ViewPreference mode
    );

    @Operation(
            summary = "Установить предпочтение отображения",
            description = """
                    Устанавливает cookie 'viewPreference' со значением режима отображения.
                    Доступные значения: compact | detailed
                    """
    )
    @ApiResponse(
            responseCode = "200",
            description = "Cookie успешно установлена",
            content = @Content(
                    mediaType = "text/plain",
                    schema = @Schema(example = "Preference обновлены")
            )
    )
    ResponseEntity<String> setViewPreference(
            @Parameter(
                    description = "Режим отображения",
                    required = true,
                    schema = @Schema(implementation = ViewPreference.class, example = "compact")
            )
            ViewPreference mode,
            HttpServletResponse response
    );
}
