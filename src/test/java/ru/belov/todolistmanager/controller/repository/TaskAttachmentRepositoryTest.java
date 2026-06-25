package ru.belov.todolistmanager.controller.repository;

import com.github.f4b6a3.uuid.UuidCreator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.postgresql.PostgreSQLContainer;
import ru.belov.todolistmanager.controller.integration.TaskHelper;
import ru.belov.todolistmanager.model.Priority;
import ru.belov.todolistmanager.model.Task;
import ru.belov.todolistmanager.model.TaskAttachment;
import ru.belov.todolistmanager.repository.TaskAttachmentRepository;
import ru.belov.todolistmanager.repository.TaskRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
class TaskAttachmentRepositoryTest extends TaskHelper {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres =
            new PostgreSQLContainer("postgres:18");

    @Autowired
    private TaskAttachmentRepository taskAttachmentRepository;

    @Autowired
    private TaskRepository taskRepository;

    @BeforeEach
    void setUp() {
        taskAttachmentRepository.deleteAll();
        taskRepository.deleteAll();
    }


    @Test
    void shouldFindByTaskId() {

        Task task = createTask();
        taskRepository.save(task);

        TaskAttachment a1 = attachment(task, "file1.pdf");
        TaskAttachment a2 = attachment(task, "file2.pdf");

        taskAttachmentRepository.saveAll(List.of(a1, a2));

        List<TaskAttachment> result = taskAttachmentRepository.findByTaskId(task.getId());

        assertAll(
                () -> assertEquals(2, result.size()),
                () -> assertTrue(result.stream().allMatch(a -> a.getTask().getId().equals(task.getId())))
        );
    }

    @Test
    void shouldReturnEmptyWhenNoAttachments() {

        Task task = createTask();
        taskRepository.save(task);

        UUID randomTaskId = UUID.randomUUID();
        List<TaskAttachment> result = taskAttachmentRepository.findByTaskId(randomTaskId);

        assertTrue(result.isEmpty());
    }

    private Task createTask() {
        return Task.builder()
                .id(UuidCreator.getTimeOrderedEpoch())
                .title("Test task")
                .description("desc")
                .completed(false)
                .createdAt(LocalDateTime.now())
                .dueDate(LocalDate.now().plusDays(1))
                .priority(Priority.HIGH)
                .tags(Set.of("work", "report"))
                .build();
    }
}