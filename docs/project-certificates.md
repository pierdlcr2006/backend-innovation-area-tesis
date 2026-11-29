# Certificados de Mi trayectoria

La migración V58 registra certificados por destinatario. El nombre del titular, título, descripción, fecha, código y verificación son datos persistidos. El indicador de verificación refleja el registro; no representa una firma digital del PDF.

Las operaciones bajo `/v1/me/certificates` requieren sesión y consultan solo registros del titular autenticado.

- `GET /v1/me/certificates` devuelve los metadatos de la lista.
- `GET /v1/me/certificates/{id}/pdf` devuelve el PDF; un ID ausente o de otro titular responde 404.
- `GET /v1/me/certificates/zip` empaqueta los PDF de la cuenta, independientemente de los filtros de la interfaz.

La migración no emite certificados. El catálogo de demostración se carga en el entorno local y no forma parte de Flyway.

La vista y el PDF usan el logotipo CDI Tecsup y una composición blanca con marco y franja geométrica azul. El medallón PNG es decorativo y forma parte de todos los diseños; el estado de verificación se muestra en la lista.
