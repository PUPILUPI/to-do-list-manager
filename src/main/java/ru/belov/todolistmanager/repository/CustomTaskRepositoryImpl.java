package ru.belov.todolistmanager.repository;

import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.belov.todolistmanager.model.Task;
import ru.belov.todolistmanager.model.TaskQuery;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;

@Component
@RequiredArgsConstructor
public class CustomTaskRepositoryImpl implements CustomTaskRepository {

    private final EntityManager em;

    @Override
    public List<Task> findAllByQuery(TaskQuery query) {
        var conditions = new StringJoiner(" and ", " where ", "");
        Map<String, Object> parameters = new HashMap<>();
        if (query.completed() != null) {
            conditions.add("t.completed is :completed");
            parameters.put("completed", query.completed());
        }
        if (query.cursor() != null) {
            conditions.add("t.id > :cursor");
            parameters.put("cursor", query.cursor());
        }
        var hqlQuery = "from Task t " + conditions + " order by t.id";
        var entityQuery = em.createQuery(hqlQuery, Task.class);
        parameters.forEach(entityQuery::setParameter);
        return entityQuery.setMaxResults(query.limit()).getResultList();
    }
}
