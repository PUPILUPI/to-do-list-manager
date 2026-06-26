package ru.belov.todolistmanager.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import ru.belov.todolistmanager.client.ExternalTasksClient;
import ru.belov.todolistmanager.dto.CursorPageResponse;
import ru.belov.todolistmanager.dto.ErrorResponse;
import ru.belov.todolistmanager.dto.TaskResponseDto;
import ru.belov.todolistmanager.exception.ExternalApiException;
import ru.belov.todolistmanager.exception.TaskNotFoundException;
import ru.belov.todolistmanager.mapper.TaskMapper;
import ru.belov.todolistmanager.model.Task;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class TasksGatewayService {

    private static final ParameterizedTypeReference<CursorPageResponse<TaskResponseDto>> CURSOR_PAGE_TYPE_REF =
            new ParameterizedTypeReference<>() {};

    private final ExternalTasksClient restClient;
    private final TaskMapper taskMapper;
    private final ObjectMapper om;

    @RateLimiter(name = "external-api")
    @CircuitBreaker(name = "external-api", fallbackMethod = "findTasksFallback")
    public List<Task> findTasks(boolean completed, int limit) {
        try {
            return restClient.get(uriBuilder ->
                            uriBuilder.path("/external/v1/tasks")
                                    .queryParam("completed", completed)
                                    .queryParam("limit", limit)
                                    .build())
                    .retrieve()
                    .body(CURSOR_PAGE_TYPE_REF)
                    .getItems()
                    .stream()
                    .map(taskMapper::toEntity)
                    .toList();
        } catch (HttpClientErrorException e) {
            throw new ExternalApiException("клиентская ошибка при получении списка задач: " + e.getStatusCode(), e);
        } catch (HttpServerErrorException e) {
            throw new ExternalApiException("ошибка сервера при получении списка задач: " + e.getStatusCode(), e);
        }
    }

    private List<Task> findTasksFallback(boolean completed, int limit, Throwable th) {
        log.warn("ошибка при запросе списка задач:", th);
        return Collections.emptyList();
    }

    @RateLimiter(name = "external-api")
    @CircuitBreaker(name = "external-api", fallbackMethod = "findTaskByIdFallback")
    public Optional<Task> findTaskById(UUID id) {
        try {
            var response = restClient.get("/external/v1/tasks/{id}", id.toString())
                    .retrieve().body(TaskResponseDto.class);
            return Optional.of(taskMapper.toEntity(response));
        } catch (HttpClientErrorException.NotFound e) {
            var externalError = tryRetrieveErrorMessage(e);
            if (externalError.isPresent()) {
                throw new TaskNotFoundException(externalError.get());
            }
            throw new TaskNotFoundException("задача не найдена | id = " + id);
        } catch (HttpClientErrorException e) {
            throw new ExternalApiException("клиентская ошибка при получении задачи: " + e.getStatusCode(), e);
        } catch (HttpServerErrorException e) {
            throw new ExternalApiException("ошибка сервера при получении задачи: " + e.getStatusCode(), e);
        }
    }

    private Optional<Task> findTaskByIdFallback(UUID id, Throwable th) {
        log.warn("ошибка при запросе задачи | id = {}", id, th);
        return Optional.empty();
    }

    @RateLimiter(name = "external-api")
    @CircuitBreaker(name = "external-api", fallbackMethod = "createTaskFallback")
    public Optional<Task> createTask(Task task) {
        try {
            var body = taskMapper.toCreateDto(task);
            var response = restClient.post("/external/v1/tasks").body(body)
                    .retrieve().body(TaskResponseDto.class);
            return Optional.of(taskMapper.toEntity(response));
        } catch (HttpClientErrorException e) {
            throw new ExternalApiException("клиентская ошибка при получении списка задач: " + e.getStatusCode(), e);
        } catch (HttpServerErrorException e) {
            throw new ExternalApiException("ошибка сервера при получении списка задач: " + e.getStatusCode(), e);
        }
    }

    private Optional<Task> createTaskFallback(Task task, Throwable th) {
        log.warn("ошибка при создании задачи", th);
        return Optional.empty();
    }

    @RateLimiter(name = "external-api")
    @CircuitBreaker(name = "external-api", fallbackMethod = "deleteTaskFallback")
    public void deleteTask(UUID id) {
        try {
            restClient.delete("/external/v1/tasks/{id}", id.toString())
                    .retrieve().toBodilessEntity();
        } catch (HttpClientErrorException e) {
            throw new ExternalApiException("клиентская ошибка при получении списка задач: " + e.getStatusCode(), e);
        } catch (HttpServerErrorException e) {
            throw new ExternalApiException("ошибка сервера при получении списка задач: " + e.getStatusCode(), e);
        }
    }

    private void deleteTaskFallback(UUID id, Throwable th) {
        log.warn("ошибка при удалении задачи | id = {}", id, th);
    }

    private Optional<String> tryRetrieveErrorMessage(HttpClientErrorException e) {
        try {
            return Optional.of(om.readValue(e.getResponseBodyAsByteArray(), ErrorResponse.class).getMessage());
        } catch (Exception ex) {
            return Optional.empty();
        }
    }
}
