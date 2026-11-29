package com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.controller;

import com.tecsup.edu.pe.innovationarea.modules.events.application.port.out.EventCoverStore;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.out.EventCoverStore.Owner;
import com.tecsup.edu.pe.innovationarea.shared.exception.ValidationException;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.util.UUID;

@RestController
public class EventCoverController {
    private final EventCoverStore covers;

    public EventCoverController(EventCoverStore covers) {
        this.covers = covers;
    }

    @GetMapping("/v1/event-editions/{id}/cover")
    @Operation(summary = "Consultar portada de edición")
    public ResponseEntity<byte[]> edition(@PathVariable UUID id, Authentication auth) {
        return read(Owner.EDITION, id, auth, "EVENT_MANAGE");
    }

    @GetMapping("/v1/event-calls/{id}/cover")
    @Operation(summary = "Consultar portada de convocatoria")
    public ResponseEntity<byte[]> call(@PathVariable UUID id, Authentication auth) {
        return read(Owner.CALL, id, auth, "CALL_MANAGE");
    }

    private ResponseEntity<byte[]> read(Owner owner, UUID id, Authentication auth, String permission) {
        boolean manager = auth != null && auth.getAuthorities().stream().anyMatch(a -> permission.equals(a.getAuthority()));
        return covers.read(owner, id, manager)
                .map(jpeg -> ResponseEntity.ok().cacheControl(CacheControl.noStore()).contentType(MediaType.IMAGE_JPEG).body(jpeg))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    static byte[] validate(MultipartFile file) {
        if (!file.isEmpty() && file.getSize() <= 2 * 1024 * 1024) {
            try (var input = file.getInputStream(); var stream = ImageIO.createImageInputStream(input)) {
                var readers = ImageIO.getImageReaders(stream);
                if (readers.hasNext()) {
                    var reader = readers.next();
                    try {
                        reader.setInput(stream);
                        if ("JPEG".equals(reader.getFormatName())
                                && (long) reader.getWidth(0) * reader.getHeight(0) <= 16_000_000
                                && reader.read(0) != null) {
                            return file.getBytes();
                        }
                    } finally {
                        reader.dispose();
                    }
                }
            } catch (IOException ignored) {
                // El contenido ilegible se reporta como error de validación.
            }
        }
        throw new ValidationException("INVALID_EVENT_COVER", "Selecciona un JPEG válido de hasta 2 MB y 16 megapíxeles.");
    }
}
