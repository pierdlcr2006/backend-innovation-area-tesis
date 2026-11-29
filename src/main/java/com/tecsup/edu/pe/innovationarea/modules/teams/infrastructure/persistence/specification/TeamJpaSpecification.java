package com.tecsup.edu.pe.innovationarea.modules.teams.infrastructure.persistence.specification;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.query.SearchTeamsQuery;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.model.TeamStatus;
import com.tecsup.edu.pe.innovationarea.modules.teams.infrastructure.persistence.entity.TeamJpaEntity;
import com.tecsup.edu.pe.innovationarea.modules.teams.infrastructure.persistence.entity.TeamMemberJpaEntity;
import com.tecsup.edu.pe.innovationarea.modules.teams.infrastructure.persistence.entity.TeamProjectJpaEntity;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class TeamJpaSpecification {

    private TeamJpaSpecification() {
    }

    public static Specification<TeamJpaEntity> from(SearchTeamsQuery query) {
        return (root, criteriaQuery, criteriaBuilder) -> {
            if (criteriaQuery != null) {
                criteriaQuery.distinct(true);
            }

            List<Predicate> predicates = new ArrayList<>();
            predicates.add(criteriaBuilder.isFalse(root.get("deleted")));

            if (hasText(query.search())) {
                String search = "%" + query.search().trim().toLowerCase() + "%";
                predicates.add(criteriaBuilder.or(
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("name")), search),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("description")), search)
                ));
            }
            if (hasText(query.campusCode())) {
                predicates.add(criteriaBuilder.equal(root.get("campusCode"), query.campusCode().trim().toUpperCase()));
            }
            if (hasText(query.status())) {
                predicates.add(criteriaBuilder.equal(root.get("status"), TeamStatus.valueOf(query.status().trim().toUpperCase())));
            }
            if (query.memberId() != null) {
                Join<TeamJpaEntity, TeamMemberJpaEntity> members = root.join("members", JoinType.INNER);
                predicates.add(criteriaBuilder.equal(members.get("userId"), query.memberId()));
                predicates.add(criteriaBuilder.isTrue(members.get("active")));
            }
            if (query.projectId() != null) {
                Join<TeamJpaEntity, TeamProjectJpaEntity> projects = root.join("projects", JoinType.INNER);
                predicates.add(criteriaBuilder.equal(projects.get("projectId"), query.projectId()));
                predicates.add(criteriaBuilder.isTrue(projects.get("active")));
            }
            if (hasText(query.tag())) {
                predicates.add(criteriaBuilder.like(criteriaBuilder.lower(root.get("tags")), "%" + query.tag().trim().toLowerCase() + "%"));
            }
            return criteriaBuilder.and(predicates.toArray(Predicate[]::new));
        };
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
