package com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.persistence.specification;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.query.SearchProjectsQuery;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectMemberRole;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectStatus;
import com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.persistence.entity.InnovationLineJpaEntity;
import com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.persistence.entity.ProjectJpaEntity;
import com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.persistence.entity.ProjectMemberJpaEntity;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class ProjectJpaSpecification {

    private ProjectJpaSpecification() {
    }

    public static Specification<ProjectJpaEntity> from(SearchProjectsQuery query) {
        return from(query, List.of());
    }

    public static Specification<ProjectJpaEntity> from(SearchProjectsQuery query, List<UUID> linkedProjects) {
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
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("description")), search),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("executiveSummary")), search)
                ));
            }
            if (hasText(query.status())) {
                predicates.add(criteriaBuilder.equal(root.get("status"), ProjectStatus.valueOf(query.status().trim().toUpperCase())));
            }
            if (hasText(query.innovationLineCode())) {
                Join<ProjectJpaEntity, InnovationLineJpaEntity> innovationLine = root.join("innovationLine", JoinType.INNER);
                predicates.add(criteriaBuilder.equal(innovationLine.get("code"), query.innovationLineCode().trim().toUpperCase()));
            }
            if (hasText(query.campusCode())) {
                predicates.add(criteriaBuilder.equal(root.get("campusCode"), query.campusCode().trim().toUpperCase()));
            }
            if (hasText(query.careerCode())) {
                predicates.add(criteriaBuilder.equal(root.get("careerCode"), query.careerCode().trim().toUpperCase()));
            }
            if (query.ownerId() != null) {
                Join<ProjectJpaEntity, ProjectMemberJpaEntity> members = root.join("members", JoinType.INNER);
                predicates.add(criteriaBuilder.equal(members.get("userId"), query.ownerId()));
                predicates.add(criteriaBuilder.equal(members.get("role"), ProjectMemberRole.OWNER));
                predicates.add(criteriaBuilder.isTrue(members.get("active")));
            }
            if (query.memberId() != null) {
                Join<ProjectJpaEntity, ProjectMemberJpaEntity> members = root.join("members", JoinType.LEFT);
                Predicate direct = criteriaBuilder.and(criteriaBuilder.equal(members.get("userId"), query.memberId()),
                        criteriaBuilder.isTrue(members.get("active")));
                predicates.add(linkedProjects.isEmpty() ? direct : criteriaBuilder.or(direct, root.get("id").in(linkedProjects)));
            }
            if (query.mentorId() != null) {
                Join<ProjectJpaEntity, ProjectMemberJpaEntity> members = root.join("members", JoinType.INNER);
                predicates.add(criteriaBuilder.equal(members.get("userId"), query.mentorId()));
                predicates.add(criteriaBuilder.equal(members.get("role"), ProjectMemberRole.MENTOR));
                predicates.add(criteriaBuilder.isTrue(members.get("active")));
            }
            if (hasText(query.tag())) {
                String tag = "%" + query.tag().trim().toLowerCase() + "%";
                predicates.add(criteriaBuilder.like(criteriaBuilder.lower(root.get("tags")), tag));
            }
            if (query.startFrom() != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("startDate"), query.startFrom()));
            }
            if (query.endTo() != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("endDate"), query.endTo()));
            }
            if (query.availableOn() != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("startDate"), query.availableOn()));
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("endDate"), query.availableOn()));
            }
            if (query.createdFrom() != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("createdAt"), query.createdFrom().atStartOfDay().toInstant(ZoneOffset.UTC)));
            }
            if (query.createdTo() != null) {
                predicates.add(criteriaBuilder.lessThan(root.get("createdAt"), query.createdTo().plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC)));
            }
            return criteriaBuilder.and(predicates.toArray(Predicate[]::new));
        };
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
