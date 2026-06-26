package ru.belov.todolistmanager.controller.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.*;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.postgresql.PostgreSQLContainer;
import ru.belov.todolistmanager.controller.integration.TaskHelper;
import ru.belov.todolistmanager.dto.CursorPageResponse;
import ru.belov.todolistmanager.dto.TaskCreateDto;
import ru.belov.todolistmanager.dto.TaskResponseDto;
import ru.belov.todolistmanager.mapper.TaskMapper;
import ru.belov.todolistmanager.model.Priority;
import ru.belov.todolistmanager.model.Task;
import ru.belov.todolistmanager.repository.TaskRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class TaskControllerTest extends TaskHelper {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres =
            new PostgreSQLContainer("postgres:18");

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private TaskMapper taskMapper;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private String baseUrl;

    private TaskCreateDto requestDto;
    private Task sampleTask;

    @BeforeEach
    void setUp() {
        baseUrl = "http://localhost:" + port + "/api/v1/tasks";

        LocalDate dueDate = LocalDate.now().plusDays(1);

        requestDto = new TaskCreateDto();
        requestDto.setTitle("Задача Егора");
        requestDto.setDescription("Собрать статистику и отправить отчет команде");
        requestDto.setDueDate(dueDate);
        requestDto.setPriority(Priority.HIGH);
        requestDto.setTags(Set.of("work", "report"));

        sampleTask = taskMapper.toEntity(requestDto);

        sampleTask.setCreatedAt(LocalDateTime.now());
        sampleTask.setId(UUID.randomUUID());
        sampleTask.setCompleted(false);

        taskRepository.deleteAll();
    }

    @Test
    void getTaskById_shouldReturnTask_whenExists() {
        taskRepository.save(sampleTask);

        ResponseEntity<TaskResponseDto> response = restTemplate.getForEntity(
                baseUrl + "/" + sampleTask.getId(),
                TaskResponseDto.class
        );


        TaskResponseDto expected = taskMapper.toResponseDto(sampleTask);
        assertAll(
                () -> assertEquals(HttpStatus.OK, response.getStatusCode()),
                () -> assertNotNull(response.getBody()),
                () -> assertEquals(expected, response.getBody())
        );
    }

    @Test
    void getTaskById_shouldReturn404_whenNotFound() {
        UUID missingId = UUID.randomUUID();

        ResponseEntity<TaskResponseDto> response = restTemplate.getForEntity(
                baseUrl + "/" + missingId,
                TaskResponseDto.class
        );

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void createTask_shouldReturnCreatedTask() {
        ResponseEntity<TaskResponseDto> response =
                restTemplate.postForEntity(baseUrl, requestDto, TaskResponseDto.class);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());

        TaskResponseDto body = response.getBody();
        assertNotNull(body);

        assertEquals(requestDto.getTitle(), body.getTitle());
        assertEquals(requestDto.getDescription(), body.getDescription());
        assertEquals(requestDto.getDueDate(), body.getDueDate());
        assertEquals(requestDto.getPriority(), body.getPriority());
        assertEquals(requestDto.getTags(), body.getTags());
    }

    @Test
    void createTask_shouldReturn400_whenInvalidTask() {
        String invalidJson = "{ \"title\": \"Test\" ";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<String> request = new HttpEntity<>(invalidJson, headers);

        ResponseEntity<String> response =
                restTemplate.postForEntity(baseUrl, request, String.class);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void deleteTask_shouldDeleteTask_whenTaskExists() {
        taskRepository.save(sampleTask);

        restTemplate.exchange(
                baseUrl + "/" + sampleTask.getId(),
                HttpMethod.DELETE,
                null,
                Void.class
        );

        ResponseEntity<TaskResponseDto> response = restTemplate.getForEntity(
                baseUrl + "/" + sampleTask.getId(),
                TaskResponseDto.class
        );

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void deleteTask_shouldReturn404_whenTaskNotFound() {
        UUID missingId = UUID.randomUUID();

        ResponseEntity<TaskResponseDto> response = restTemplate.exchange(
                baseUrl + "/" + missingId,
                HttpMethod.DELETE,
                null,
                TaskResponseDto.class
        );

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void updateTask_shouldReturn200_whenUpdateExistingTask() {
        taskRepository.save(sampleTask);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Task> request = new HttpEntity<>(sampleTask, headers);

        ResponseEntity<TaskResponseDto> response = restTemplate.exchange(
                baseUrl + "/" + sampleTask.getId(),
                HttpMethod.PUT,
                request,
                TaskResponseDto.class
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());

        TaskResponseDto expected = taskMapper.toResponseDto(sampleTask);
        assertEquals(expected, response.getBody());
    }

    @Test
    void updateTask_shouldReturn404_whenTaskNotFound() {
        UUID missingId = sampleTask.getId();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Task> request = new HttpEntity<>(sampleTask, headers);

        ResponseEntity<TaskResponseDto> response = restTemplate.exchange(
                baseUrl + "/" + missingId,
                HttpMethod.PUT,
                request,
                TaskResponseDto.class
        );

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    @SuppressWarnings("unchecked")
    void getTasks_shouldReturnListOfTasks() throws JsonProcessingException {
        taskRepository.save(sampleTask);

        ResponseEntity<CursorPageResponse> response =
                restTemplate.getForEntity(baseUrl, CursorPageResponse.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());

        List<TaskResponseDto> actual = response.getBody().getItems().stream()
                .map(item -> objectMapper.convertValue(item, TaskResponseDto.class))
                .toList();

        List<TaskResponseDto> expected = List.of(taskMapper.toResponseDto(sampleTask));

        actual.forEach(task -> task.setCreatedAt(null));
        expected.forEach(task -> task.setCreatedAt(null));

        assertEquals(
                objectMapper.writeValueAsString(expected),
                objectMapper.writeValueAsString(actual)
        );
    }
}
