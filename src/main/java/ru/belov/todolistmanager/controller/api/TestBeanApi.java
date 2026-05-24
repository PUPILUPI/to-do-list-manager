package ru.belov.todolistmanager.controller.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

@Tag(
        name = "Test Beans",
        description = "Эндпоинты для проверки Spring Bean scopes (RequestScope и PrototypeScope)"
)
public interface TestBeanApi {

    @Operation(
            summary = "Проверка RequestScopedBean",
            description = """
                    Проверяет поведение RequestScope бина.
                    Ожидается, что в рамках одного запроса Spring возвращает один и тот же экземпляр.
                    """
    )
    @ApiResponse(
            responseCode = "200",
            description = "Результат проверки RequestScopedBean",
            content = @Content(
                    mediaType = "text/plain",
                    schema = @Schema(type = "string", example = "Результат проверки RequestScopeBean - true")
            )
    )
    ResponseEntity<String> showRequestBean();

    @Operation(
            summary = "Проверка PrototypeScopedBean",
            description = """
                    Проверяет поведение PrototypeScope бина.
                    Ожидается, что каждый вызов ApplicationContext.getBean()
                    возвращает новый экземпляр.
                    """
    )
    @ApiResponse(
            responseCode = "200",
            description = "Результат проверки PrototypeScopedBean",
            content = @Content(
                    mediaType = "text/plain",
                    schema = @Schema(type = "string", example = "Результат проверки PrototypeScopeBean - false")
            )
    )
    ResponseEntity<String> showPrototypeBean();
}
