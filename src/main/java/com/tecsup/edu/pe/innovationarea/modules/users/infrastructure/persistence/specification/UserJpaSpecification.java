package com.tecsup.edu.pe.innovationarea.modules.users.infrastructure.persistence.specification;

import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.query.SearchUsersQuery;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.UserStatus;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.UserType;
import com.tecsup.edu.pe.innovationarea.modules.users.infrastructure.persistence.entity.UserManagementRoleJpaEntity;
import com.tecsup.edu.pe.innovationarea.modules.users.infrastructure.persistence.entity.UserManagementUserJpaEntity;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class UserJpaSpecification {

    private UserJpaSpecification() {
    }

    public static Specification<UserManagementUserJpaEntity> from(SearchUsersQuery query) {
        return (root, criteriaQuery, criteriaBuilder) -> {
            if (criteriaQuery != null) {
                criteriaQuery.distinct(true);
            }

            List<Predicate> predicates = new ArrayList<>();
            if (hasText(query.search())) {
                String search = "%" + query.search().trim().toLowerCase() + "%";
                predicates.add(criteriaBuilder.or(
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("firstName")), search),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("lastName")), search),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("fullName")), search),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("email")), search)
                ));
            }
            if (hasText(query.userType())) {
                predicates.add(criteriaBuilder.equal(root.get("userType"), UserType.valueOf(query.userType().trim().toUpperCase())));
            }
            if (hasText(query.status())) {
                predicates.add(criteriaBuilder.equal(root.get("status"), UserStatus.valueOf(query.status().trim().toUpperCase())));
            }
            if (hasText(query.campusCode())) {
                predicates.add(criteriaBuilder.equal(root.get("campusCode"), query.campusCode().trim().toUpperCase()));
            }
            if (hasText(query.careerCode())) {
                predicates.add(criteriaBuilder.equal(root.get("careerCode"), query.careerCode().trim().toUpperCase()));
            }
            if (hasText(query.areaCode())) {
                predicates.add(criteriaBuilder.equal(root.get("areaCode"), query.areaCode().trim().toUpperCase()));
            }
            if (hasText(query.roleCode())) {
                Join<UserManagementUserJpaEntity, UserManagementRoleJpaEntity> roles = root.join("roles", JoinType.INNER);
                predicates.add(criteriaBuilder.equal(roles.get("code"), query.roleCode().trim().toUpperCase()));
            }
            return criteriaBuilder.and(predicates.toArray(Predicate[]::new));
        };
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
