package ru.belov.todolistmanager.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.*;
import ru.belov.todolistmanager.bean.PrototypeScopedBean;
import ru.belov.todolistmanager.model.Task;
import ru.belov.todolistmanager.repository.InMemoryTaskRepository;
import ru.belov.todolistmanager.repository.TaskRepository;
import ru.belov.todolistmanager.service.TaskService;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class TaskControllerTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    @Qualifier("testTaskRepository")
    private TaskRepository<Task> taskRepository;

    private String baseUrl;

    private Task sampleTask;

    @TestConfiguration
    static class TestConfig {
        @Bean
        public TaskRepository<Task> testTaskRepository() {
            return Mockito.spy(new InMemoryTaskRepository());
        }

        @Bean
        @Primary
        public TaskService testSpyTaskService(@Value("${app.name}") String appName,
                                              @Qualifier("testTaskRepository") TaskRepository<Task> testTaskRepository,
                                              ObjectProvider<PrototypeScopedBean> prototypeProvider,
                                              Map<UUID, Task> storage
        ) {
            return Mockito.spy(new TaskService(
                    appName,
                    testTaskRepository,
                    prototypeProvider,
                    storage));
        }
    }

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        baseUrl = "http://localhost:" + port + "/api/tasks";
        sampleTask = new Task(
                UUID.randomUUID(),
                "Задача Егора",
                "мемеме бебебе",
                false
        );
        Mockito.reset(taskRepository);
    }

    @Test
    void getTaskById_shouldReturnTask_whenExists() {
        Mockito.doReturn(Optional.of(sampleTask)).when(taskRepository).findById(sampleTask.getId());

        ResponseEntity<Task> response = restTemplate.getForEntity(baseUrl + "/" + sampleTask.getId(), Task.class);

        assertAll("Проверка ответа на GET /tasks/{id}",
                () -> assertEquals(HttpStatus.OK, response.getStatusCode()),
                () -> {
                    assertNotNull(response.getBody());
                    assertEquals(sampleTask, response.getBody());
                });
    }

    @Test
    void getTaskById_shouldReturn404_whenNotFound() {
        UUID missingId = UUID.randomUUID();
        Mockito.doReturn(Optional.empty()).when(taskRepository).findById(missingId);

        ResponseEntity<Task> response = restTemplate.getForEntity(baseUrl + "/" + missingId, Task.class);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void createTask_shouldReturnCreatedTask() {
        Mockito.doReturn(sampleTask).when(taskRepository).save(Mockito.any(Task.class));

        ResponseEntity<Task> response = restTemplate.postForEntity(baseUrl, sampleTask, Task.class);
        Task createdTask = response.getBody();

        assertAll("POST /tasks позитивный",
                () -> assertEquals(HttpStatus.OK, response.getStatusCode()),
                () -> {
                    assertNotNull(createdTask);
                    assertEquals(sampleTask.getTitle(), createdTask.getTitle());
                },
                () -> {
                    assertNotNull(createdTask);
                    assertEquals(sampleTask.getDescription(), createdTask.getDescription());
                },
                () -> {
                    assertNotNull(createdTask);
                    assertEquals(sampleTask.isCompleted(), createdTask.isCompleted());
                }
        );
    }

    @Test
    void createTask_shouldReturn500_whenInvalidTask() {
        String invalidJson = "{ \"title\": \"Test\" ";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<String> request = new HttpEntity<>(invalidJson, headers);

        ResponseEntity<String> response = restTemplate.postForEntity(baseUrl, request, String.class);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    @Test
    void deleteTask_shouldCallRepository_whenExists() {
        Mockito.doReturn(Optional.of(sampleTask)).when(taskRepository).findById(sampleTask.getId());
        Mockito.doNothing().when(taskRepository).deleteById(sampleTask.getId());

        ResponseEntity<Task> response = restTemplate.exchange(
                baseUrl + "/" + sampleTask.getId(),
                HttpMethod.DELETE,
                null,
                Task.class
        );

        assertAll("DELETE /tasks/{id} проверка кода ответа и вызовов",
                () -> assertEquals(HttpStatus.OK, response.getStatusCode()),
                () -> Mockito.verify(taskRepository).findById(sampleTask.getId()),
                () -> Mockito.verify(taskRepository).deleteById(sampleTask.getId()),
                () -> assertEquals(sampleTask, response.getBody())
        );
    }

    @Test
    void deleteTask_shouldReturn404_whenTaskNotFound() {
        UUID missingId = UUID.randomUUID();

        Mockito.doReturn(Optional.empty()).when(taskRepository).findById(missingId);

        ResponseEntity<Task> response = restTemplate.exchange(
                baseUrl + "/" + missingId,
                HttpMethod.DELETE,
                null,
                Task.class
        );

        assertAll("DELETE /tasks/{id} проверка 404",
                () -> assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode()),
                () -> Mockito.verify(taskRepository, Mockito.never()).deleteById(Mockito.any(UUID.class))
        );
    }

    @Test
    void updateTask_shouldReturn200_whenUpdateExistingTask() {

        Mockito.doReturn(Optional.of(sampleTask)).when(taskRepository).findById(sampleTask.getId());
        Mockito.doReturn(sampleTask).when(taskRepository).update(sampleTask);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Task> request = new HttpEntity<>(sampleTask, headers);

        ResponseEntity<Task> response = restTemplate.exchange(
                baseUrl + "/" + sampleTask.getId(),
                HttpMethod.PUT,
                request,
                Task.class
        );

        assertAll("PUT /tasks/{id} проверка 200",
                () -> assertEquals(HttpStatus.OK, response.getStatusCode()),
                () -> assertEquals(sampleTask, response.getBody())
        );
    }


    @Test
    void updateTask_shouldReturn404_whenTaskNotFound() {
        UUID missingId = sampleTask.getId();

        Mockito.doReturn(Optional.empty()).when(taskRepository).findById(missingId);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Task> request = new HttpEntity<>(sampleTask, headers);

        ResponseEntity<Task> response = restTemplate.exchange(
                baseUrl + "/" + missingId,
                HttpMethod.PUT,
                request,
                Task.class
        );

        assertAll("PUT /tasks/{id} проверка 404",
                () -> assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode())
        );
    }

    @Test
    void getTasks_shouldReturnListOfTasks() {
        List<Task> expectedTasks = new ArrayList<>(List.of(sampleTask));
        Mockito.doReturn(expectedTasks).when(taskRepository).findAll();

        ResponseEntity<Task[]> response = restTemplate.getForEntity(baseUrl, Task[].class);
        assertNotNull(response.getBody());
        List<Task> foundedTasks = Arrays.asList(response.getBody());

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
