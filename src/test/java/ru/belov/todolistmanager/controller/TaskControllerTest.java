package ru.belov.todolistmanager.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import ru.belov.todolistmanager.dto.ResponseTaskDto;
import ru.belov.todolistmanager.mapper.TaskMapper;
import ru.belov.todolistmanager.model.Task;
import ru.belov.todolistmanager.repository.TaskRepository;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class TaskControllerTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;
    @Autowired
    private TaskMapper taskMapper;

    @MockitoSpyBean
    private TaskRepository<Task> taskRepository;

    private String baseUrl;

    private Task sampleTask;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        baseUrl = "http://localhost:" + port + "/api/v1/tasks";
        sampleTask = Task.builder()
                .id(UUID.randomUUID())
                .title("Задача Егора")
                .description("мемеме бебебе")
                .completed(false)
                .build();

        Mockito.reset(taskRepository);
    }

    @Test
    void getTaskById_shouldReturnTask_whenExists() {
        Mockito.doReturn(Optional.of(sampleTask)).when(taskRepository).findById(sampleTask.getId());

        ResponseEntity<ResponseTaskDto> response = restTemplate.getForEntity(
                                                                    baseUrl + "/" + sampleTask.getId(),
                                                                        ResponseTaskDto.class);

        ResponseTaskDto expectedBody = taskMapper.toResponseDto(sampleTask);

        assertAll("Проверка ответа на GET /tasks/{id}",
                () -> assertEquals(HttpStatus.OK, response.getStatusCode()),
                () -> {
                    assertNotNull(response.getBody());
                    assertEquals(expectedBody, response.getBody());
                });
    }

    @Test
    void getTaskById_shouldReturn404_whenNotFound() {
        UUID missingId = UUID.randomUUID();
        Mockito.doReturn(Optional.empty()).when(taskRepository).findById(missingId);

        ResponseEntity<ResponseTaskDto> response = restTemplate.getForEntity(baseUrl + "/" + missingId, ResponseTaskDto.class);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void createTask_shouldReturnCreatedTask() {
        Mockito.doReturn(sampleTask).when(taskRepository).save(Mockito.any(Task.class));

        ResponseEntity<ResponseTaskDto> response = restTemplate.postForEntity(baseUrl, sampleTask, ResponseTaskDto.class);
        ResponseTaskDto createdTask = response.getBody();

        ResponseTaskDto expectedBody = taskMapper.toResponseDto(sampleTask);

        assertAll("POST /tasks позитивный",
                () -> assertEquals(HttpStatus.CREATED, response.getStatusCode()),
                () -> {
                    assertNotNull(createdTask);
                    assertEquals(expectedBody.getTitle(), createdTask.getTitle());
                },
                () -> {
                    assertNotNull(createdTask);
                    assertEquals(expectedBody.getDescription(), createdTask.getDescription());
                },
                () -> {
                    assertNotNull(createdTask);
                    assertEquals(expectedBody.isCompleted(), createdTask.isCompleted());
                }
        );
    }

    @Test
    void createTask_shouldReturn400_whenInvalidTask() {
        String invalidJson = "{ \"title\": \"Test\" ";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<String> request = new HttpEntity<>(invalidJson, headers);

        ResponseEntity<String> response = restTemplate.postForEntity(baseUrl, request, String.class);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void deleteTask_shouldReturnDeletedTask_whenTaskExists() {
        Mockito.doReturn(sampleTask).when(taskRepository).deleteById(sampleTask.getId());

        ResponseEntity<ResponseTaskDto> response = restTemplate.exchange(
                baseUrl + "/" + sampleTask.getId(),
                HttpMethod.DELETE,
                null,
                ResponseTaskDto.class
        );

        ResponseTaskDto expectedBody = taskMapper.toResponseDto(sampleTask);

        assertAll("DELETE /tasks/{id} проверка кода ответа и вызовов",
                () -> assertEquals(HttpStatus.OK, response.getStatusCode()),
                () -> Mockito.verify(taskRepository).deleteById(sampleTask.getId()),
                () -> assertEquals(expectedBody, response.getBody())
        );
    }

    @Test
    void deleteTask_shouldReturn404_whenTaskNotFound() {

        UUID missingId = UUID.randomUUID();
        Mockito.doReturn(null).when(taskRepository).deleteById(missingId);

        ResponseEntity<ResponseTaskDto> response = restTemplate.exchange(
                baseUrl + "/" + missingId,
                HttpMethod.DELETE,
                null,
                ResponseTaskDto.class
        );

        assertAll("DELETE /tasks/{id} проверка 404",
                () -> assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode()),
                () -> Mockito.verify(taskRepository).deleteById(Mockito.any(UUID.class))
        );
    }

    @Test
    void updateTask_shouldReturn200_whenUpdateExistingTask() {

        Mockito.doReturn(Optional.of(sampleTask)).when(taskRepository).findById(sampleTask.getId());
        Mockito.doReturn(sampleTask).when(taskRepository).update(sampleTask);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Task> request = new HttpEntity<>(sampleTask, headers);

        ResponseEntity<ResponseTaskDto> response = restTemplate.exchange(
                baseUrl + "/" + sampleTask.getId(),
                HttpMethod.PUT,
                request,
                ResponseTaskDto.class
        );

        ResponseTaskDto expectedBody = taskMapper.toResponseDto(sampleTask);

        assertAll("PUT /tasks/{id} проверка 200",
                () -> assertEquals(HttpStatus.OK, response.getStatusCode()),
                () -> assertEquals(expectedBody, response.getBody())
        );
    }


    @Test
    void updateTask_shouldReturn404_whenTaskNotFound() {
        UUID missingId = sampleTask.getId();

        Mockito.doReturn(Optional.empty()).when(taskRepository).findById(missingId);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Task> request = new HttpEntity<>(sampleTask, headers);

        ResponseEntity<ResponseTaskDto> response = restTemplate.exchange(
                baseUrl + "/" + missingId,
                HttpMethod.PUT,
                request,
                ResponseTaskDto.class
        );

        assertAll("PUT /tasks/{id} проверка 404",
                () -> assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode())
        );
    }

    @Test
    void getTasks_shouldReturnListOfTasks() {
        List<Task> tasks = new ArrayList<>(List.of(sampleTask));
        Mockito.doReturn(tasks).when(taskRepository).findAll();
        List<ResponseTaskDto> expectedTasks = tasks.stream().map(taskMapper::toResponseDto).toList();

        ResponseEntity<ResponseTaskDto[]> response = restTemplate.getForEntity(baseUrl, ResponseTaskDto[].class);

        assertNotNull(response.getBody());
        List<ResponseTaskDto> foundedTasks = Arrays.asList(response.getBody());

        assertAll("GET /tasks позитивный",
                () -> assertEquals(HttpStatus.OK, response.getStatusCode()),
                () -> assertEquals(expectedTasks, foundedTasks)
        );
    }

    @Test
    void getTasks_shouldReturn500_whenServiceFails() {
        Mockito.doThrow(new RuntimeException("Service error")).when(taskRepository).findAll();

        ResponseEntity<String> response = restTemplate.getForEntity(baseUrl, String.class);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }
}
