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
import ru.belov.todolistmanager.dto.TaskCreateDto;
import ru.belov.todolistmanager.dto.TaskResponseDto;
import ru.belov.todolistmanager.mapper.TaskMapper;
import ru.belov.todolistmanager.model.Priority;
import ru.belov.todolistmanager.model.Task;
import ru.belov.todolistmanager.repository.TaskRepository;

import java.time.LocalDate;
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

    private TaskCreateDto requestDto;
    private Task sampleTask;

    @BeforeEach
    @SuppressWarnings("unchecked")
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

        sampleTask.setId(UUID.randomUUID());
        sampleTask.setCompleted(false);

        Mockito.reset(taskRepository);
    }

    @Test
    void getTaskById_shouldReturnTask_whenExists() {
        Mockito.doReturn(Optional.of(sampleTask)).when(taskRepository).findById(sampleTask.getId());

        ResponseEntity<TaskResponseDto> response = restTemplate.getForEntity(
                baseUrl + "/" + sampleTask.getId(),
                TaskResponseDto.class);

        TaskResponseDto expectedBody = taskMapper.toResponseDto(sampleTask);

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

        ResponseEntity<TaskResponseDto> response = restTemplate.getForEntity(baseUrl + "/" + missingId, TaskResponseDto.class);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void createTask_shouldReturnCreatedTask() {

        Mockito.doReturn(sampleTask).when(taskRepository).save(Mockito.any(Task.class));

        ResponseEntity<TaskResponseDto> response =
                restTemplate.postForEntity(
                        baseUrl,
                        requestDto,
                        TaskResponseDto.class
                );

        TaskResponseDto body = response.getBody();
        assertNotNull(body);

        assertAll(
                () -> assertEquals(HttpStatus.CREATED, response.getStatusCode()),

                () -> assertEquals(requestDto.getTitle(), body.getTitle()),
                () -> assertEquals(requestDto.getDescription(), body.getDescription()),
                () -> assertEquals(sampleTask.isCompleted(), body.isCompleted()),
                () -> assertEquals(sampleTask.getCreatedAt(), body.getCreatedAt()),
                () -> assertEquals(requestDto.getDueDate(), body.getDueDate()),
                () -> assertEquals(requestDto.getPriority(), body.getPriority()),
                () -> assertEquals(requestDto.getTags(), body.getTags())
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

        ResponseEntity<TaskResponseDto> response = restTemplate.exchange(
                baseUrl + "/" + sampleTask.getId(),
                HttpMethod.DELETE,
                null,
                TaskResponseDto.class
        );

        TaskResponseDto expectedBody = taskMapper.toResponseDto(sampleTask);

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

        ResponseEntity<TaskResponseDto> response = restTemplate.exchange(
                baseUrl + "/" + missingId,
                HttpMethod.DELETE,
                null,
                TaskResponseDto.class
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

        ResponseEntity<TaskResponseDto> response = restTemplate.exchange(
                baseUrl + "/" + sampleTask.getId(),
                HttpMethod.PUT,
                request,
                TaskResponseDto.class
        );

        TaskResponseDto expectedBody = taskMapper.toResponseDto(sampleTask);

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

        ResponseEntity<TaskResponseDto> response = restTemplate.exchange(
                baseUrl + "/" + missingId,
                HttpMethod.PUT,
                request,
                TaskResponseDto.class
        );

        assertAll("PUT /tasks/{id} проверка 404",
                () -> assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode())
        );
    }

    @Test
    void getTasks_shouldReturnListOfTasks() {
        List<Task> tasks = new ArrayList<>(List.of(sampleTask));
        Mockito.doReturn(tasks).when(taskRepository).findAll();
        List<TaskResponseDto> expectedTasks = tasks.stream().map(taskMapper::toResponseDto).toList();

        ResponseEntity<TaskResponseDto[]> response = restTemplate.getForEntity(baseUrl, TaskResponseDto[].class);

        assertNotNull(response.getBody());
        List<TaskResponseDto> foundedTasks = Arrays.asList(response.getBody());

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
