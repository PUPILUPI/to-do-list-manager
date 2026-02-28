package ru.belov.todolistmanager.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Глобальный обработчик исключений для REST-контроллеров.
 * <p>
 * Обрабатывает следующие типы исключений:
 * </p>
 * <ul>
 *     <li>{@link NoSuchElementException} - возвращает HTTP 404 Not Found</li>
 *     <li>{@link Exception} - все остальные неперехваченные исключения возвращают HTTP 500 Internal Server Error</li>
 * </ul>
 * <p>
 * Формат ответа JSON:
 * <pre>
 * {
 *     "message": "Описание ошибки",
 *     "status": 404 или 500
 * }
 * </pre>
 * </p>
 * <p>
 * Это позволяет клиенту API получать структурированную информацию о возникших ошибках
 * и упрощает отладку.
 * </p>
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(NoSuchElementException ex) {
        Map<String, Object> body = new HashMap<>();
        body.put("message", ex.getMessage());
        body.put("status", HttpStatus.NOT_FOUND.value());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleOther(Exception ex) {
        Map<String, Object> body = new HashMap<>();
        body.put("message", ex.getMessage());
        body.put("status", HttpStatus.INTERNAL_SERVER_ERROR.value());

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }
}
