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

        var conditions = new StringJoiner(" and ");
        Map<String, Object> parameters = new HashMap<>();

        if (query.completed() != null) {
            conditions.add("t.completed is :completed");
            parameters.put("completed", query.completed());
        }

        if (query.cursor() != null) {
            conditions.add("t.id > :cursor");
            parameters.put("cursor", query.cursor());
        }

        var hql = new StringBuilder("from Task t");

        if (conditions.length() > 0) {
            hql.append(" where ").append(conditions);
        }

        hql.append(" order by t.id");

        var entityQuery = em.createQuery(hql.toString(), Task.class);
        parameters.forEach(entityQuery::setParameter);
        return entityQuery.setMaxResults(query.limit()).getResultList();
    }
}
