package com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.persistence.adapter;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectRubricRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectRubric;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import java.util.Optional;
import java.util.UUID;

@Component
public class JdbcProjectRubricRepositoryAdapter implements ProjectRubricRepositoryPort {
    private final JdbcTemplate jdbc;

    public JdbcProjectRubricRepositoryAdapter(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<ProjectRubric> findById(UUID id) {
        return jdbc.query("SELECT id, name, description FROM projects.rubrics WHERE id = ? AND active = TRUE",
                (rs, row) -> new ProjectRubric(rs.getObject("id", UUID.class), rs.getString("name"),
                        rs.getString("description"), jdbc.query("""
                        SELECT id, name, description, weight_percent, max_score, order_index
                          FROM projects.rubric_criteria WHERE rubric_id = ? ORDER BY order_index
                        """, (criterion, index) -> new ProjectRubric.Criterion(
                        criterion.getObject("id", UUID.class), criterion.getString("name"),
                        criterion.getString("description"), criterion.getInt("weight_percent"),
                        criterion.getBigDecimal("max_score"), criterion.getInt("order_index")), id)), id)
                .stream().findFirst();
    }
}
