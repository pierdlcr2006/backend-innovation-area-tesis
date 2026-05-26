package com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.persistence.mapper;

import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.InnovationLine;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.InnovationLineId;
import com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.persistence.entity.InnovationLineJpaEntity;

public final class InnovationLinePersistenceMapper {

    private InnovationLinePersistenceMapper() {
    }

    public static InnovationLine toDomain(InnovationLineJpaEntity entity) {
        return new InnovationLine(
                new InnovationLineId(entity.getId()),
                entity.getCode(),
                entity.getName(),
                entity.getDescription(),
                entity.isActive(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    public static InnovationLineJpaEntity toEntity(InnovationLine innovationLine) {
        InnovationLineJpaEntity entity = new InnovationLineJpaEntity();
        entity.setId(innovationLine.id().value());
        entity.setCode(innovationLine.code());
        entity.setName(innovationLine.name());
        entity.setDescription(innovationLine.description());
        entity.setActive(innovationLine.active());
        entity.setCreatedAt(innovationLine.createdAt());
        entity.setUpdatedAt(innovationLine.updatedAt());
        return entity;
    }
}
