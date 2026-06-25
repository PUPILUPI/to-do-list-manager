package ru.belov.todolistmanager.controller.repository;

import com.github.f4b6a3.uuid.UuidCreator;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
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
class TaskRepositoryTest extends TaskHelper {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres =
            new PostgreSQLContainer("postgres:18");


    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private TaskAttachmentRepository taskAttachmentRepository;

    @Autowired
    EntityManager entityManager;

    private Task highPriorityUncompletedTask;
    private Task lowPriorityUncompletedTask;
    private Task completedTask;

    @BeforeEach
    void setUp() {
        taskAttachmentRepository.deleteAll();
        taskRepository.deleteAll();

        seedData();

        entityManager.flush();
        entityManager.clear();
    }

    private void seedData() {

        highPriorityUncompletedTask = createTaskByPriorityAndCopleted(Priority.HIGH, false);

        lowPriorityUncompletedTask = createTaskByPriorityAndCopleted(Priority.LOW, false);

        completedTask = createTaskByPriorityAndCopleted(Priority.HIGH, true);

        taskRepository.saveAll(List.of(
                highPriorityUncompletedTask,
                lowPriorityUncompletedTask,
                completedTask
        ));
    }

    @Test
    void shouldFindByCompletedAndPriority() {

        List<Task> result = taskRepository.findByCompletedAndPriority(false, Priority.HIGH);

        assertAll(
                () -> assertEquals(1, result.size()),
                () -> assertEquals(highPriorityUncompletedTask.getId(), result.getFirst().getId())
        );
    }

    @Test
    void shouldFindByPriority() {

        List<Task> result = taskRepository.findByPriority(Priority.HIGH);

        assertAll(
                () -> assertEquals(2, result.size()),
                () -> assertTrue(
                        result.stream().allMatch(task -> task.getPriority() == Priority.HIGH)
                )
        );
    }

    @Test
    void shouldFindByCompleted() {

        List<Task> result = taskRepository.findByCompleted(true);

        assertAll(
                () -> assertEquals(1, result.size()),
                () -> assertEquals(completedTask.getId(), result.getFirst().getId())
        );
    }

    @Test
    void shouldFindTasksDueInNext7Days() {

        List<Task> result = taskRepository.findTasksDueInNext7Days(LocalDate.now().plusDays(7));

        assertAll(
                () -> assertEquals(3, result.size()),
                () -> assertTrue(
                        result.stream().allMatch(task -> task.getDueDate().isBefore(LocalDate.now().plusDays(7)))
                )
        );
    }

    @Test
    void shouldUpdateTasksByIds() {

        int updated = taskRepository.updateTasksByIds(
                List.of(highPriorityUncompletedTask.getId(), lowPriorityUncompletedTask.getId())
        );

        entityManager.flush();
        entityManager.clear();

        Task updatedTask1 =
                taskRepository.findById(highPriorityUncompletedTask.getId()).orElseThrow();

        Task updatedTask2 =
                taskRepository.findById(lowPriorityUncompletedTask.getId()).orElseThrow();

        assertAll(
                () -> assertEquals(2, updated),
                () -> assertTrue(updatedTask1.isCompleted()),
                () -> assertTrue(updatedTask2.isCompleted())
        );
    }

    @Test
    void shouldFindTaskWithAttachments() {

        TaskAttachment attachment = attachment(highPriorityUncompletedTask, "file.pdf");
        taskAttachmentRepository.save(attachment);

        entityManager.flush();
        entityManager.clear();

        Pageable pageable = PageRequest.of(0, 10);

        List<Task> result = taskRepository.findTaskWithAttachments(pageable);

        Task task = result.stream()
                .filter(t -> t.getId().equals(highPriorityUncompletedTask.getId()))
                .findFirst()
                .orElseThrow();

        assertAll(
                () -> assertEquals(1, task.getAttachments().size())
        );
    }

    @Test
    void shouldFindTaskWithAttachmentsWithCursor() {

        Task secondCreatedTask = lowPriorityUncompletedTask;
        TaskAttachment attachment = attachment(secondCreatedTask, "file.pdf");
        taskAttachmentRepository.save(attachment);

        entityManager.flush();
        entityManager.clear();

        UUID cursor = secondCreatedTask.getId();
        Pageable pageable = PageRequest.of(0, 10);

        List<Task> result = taskRepository.findTaskWithAttachmentsWithCursor(
                cursor,
                pageable
        );

        assertAll(
                () -> assertFalse(result.isEmpty()),
                () -> assertTrue(result.stream()
                        .allMatch(task -> task.getId().compareTo(cursor) > 0))
        );
    }

    @Test
    void shouldFindAllByOrderById() {

        Pageable pageable = PageRequest.of(0, 10);

        List<Task> result = taskRepository.findAllByOrderById(pageable);

        assertEquals(3, result.size());

        List<UUID> ids = result.stream()
                .map(Task::getId)
                .toList();

        List<UUID> sortedIds = ids.stream().sorted().toList();

        assertEquals(sortedIds, ids);
    }

    @Test
    void shouldFindByIdGreaterThanOrderById() {

        Task firstCreatedTask = highPriorityUncompletedTask;
        UUID cursor = firstCreatedTask.getId();

        Pageable pageable = PageRequest.of(0, 10);

        List<Task> result =
                taskRepository.findByIdGreaterThanOrderById(
                        cursor,
                        pageable
                );
        assertAll(
                () -> assertFalse(result.isEmpty()),
                () -> assertTrue(result.stream()
                        .allMatch(task -> task.getId().compareTo(cursor) > 0))
        );
    }

    @Test
    void shouldSaveTaskWithAttachment() {

        Task task = createTaskByPriorityAndCopleted(Priority.MEDIUM, false);
        TaskAttachment attachment = attachment(task, "document.pdf");
        task.getAttachments().add(attachment);
        taskRepository.save(task);

        entityManager.flush();
        entityManager.clear();

        Task savedTask = taskRepository.findById(task.getId()).orElseThrow();

        assertAll(
                () -> assertEquals(task.getId(), savedTask.getId()),
                () -> assertEquals(1, savedTask.getAttachments().size())
        );
    }

    private Task createTaskByPriorityAndCopleted(Priority priority, boolean completed) {
        return Task.builder()
                .id(UuidCreator.getTimeOrderedEpoch())
                .title("Test task")
                .description("desc")
                .completed(completed)
                .createdAt(LocalDateTime.now())
                .dueDate(LocalDate.now().plusDays(1))
                .priority(priority)
                .tags(Set.of("work", "report"))
                .build();
    }
}
