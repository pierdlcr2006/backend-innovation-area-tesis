package com.tecsup.edu.pe.innovationarea.modules.events.application.port.out;

import java.util.Optional;
import java.util.UUID;

public interface EventCoverStore {
    enum Owner { EDITION, CALL }
    void save(Owner owner, UUID id, byte[] jpeg);
    Optional<byte[]> read(Owner owner, UUID id, boolean includeUnpublished);
}
