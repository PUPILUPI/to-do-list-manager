package ru.belov.todolistmanager.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.belov.todolistmanager.model.Priority;
import ru.belov.todolistmanager.model.Task;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface TaskRepository extends JpaRepository<Task, UUID> {

    List<Task> findByCompletedAndPriority(boolean completed, Priority priority);

    List<Task> findByPriority(Priority priority);

    List<Task> findByCompleted(boolean completed);

    @Query(value = """
                    SELECT *
                    FROM to_do_list.task t
                    WHERE t.due_date BETWEEN CURRENT_DATE AND :endDate
                   """,
            nativeQuery = true)
    List<Task> findTasksDueInNext7Days(@Param("endDate") LocalDate endDate);
}
