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
}
