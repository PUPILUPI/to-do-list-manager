package ru.belov.todolistmanager.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import ru.belov.todolistmanager.dto.TaskPriorityStatsDto;
import ru.belov.todolistmanager.model.Priority;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Service
public class TaskStatisticsJdbcService {

    private final JdbcTemplate jdbcTemplate;

    public TaskStatisticsJdbcService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<TaskPriorityStatsDto> getTasksCountByPriority() {

        String sql = """
            SELECT priority, COUNT(*) as qty
            FROM to_do_list.task
            GROUP BY priority
        """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> mapRow(rs));
    }

    private TaskPriorityStatsDto mapRow(ResultSet rs) throws SQLException {
        return TaskPriorityStatsDto.builder()
                .priority(Priority.valueOf(rs.getString("priority")))
                .count(rs.getLong("qty"))
                .build();
    }
}
