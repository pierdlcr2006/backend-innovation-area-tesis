# Conversación privada por proyecto (P3)

La API se limita al mentor activo y a integrantes activos del proyecto o de equipos vinculados. Un docente que dejó de ser mentor no conserva acceso por permanecer en el equipo. La autorización se comprueba tanto en REST como en el caso de uso; los coordinadores no obtienen acceso por su permiso global si no participan en el proyecto.

- `GET /v1/projects/{projectId}/messages?afterId=&limit=50`: sin cursor devuelve los últimos mensajes (máximo 100) en orden cronológico. Para sondeo, el frontend guarda `nextCursor` y lo envía como `afterId` en la siguiente petición. El cursor usa fecha e ID y no pierde mensajes creados en el mismo instante.
- `POST /v1/projects/{projectId}/messages` con JSON `{"text":"..."}`: mensaje de texto de 1 a 4000 caracteres.
- La misma ruta con `multipart/form-data`: parte `text` y hasta tres partes `files`. Admite PDF, PNG, JPEG, DOCX, XLSX o ZIP. También rigen los límites multipart configurados para el servidor.
- `GET /v1/projects/{projectId}/messages/{messageId}/attachments/{attachmentId}`: descarga autenticada. Cada elemento de `attachments` trae `downloadPath`, nombre, tipo MIME y tamaño; no expone la clave de almacenamiento.

Las respuestas incluyen ID del mensaje, ID y nombre del autor, texto, instante UTC y adjuntos. La carga usa el proveedor de documentos de proyectos (`local` o `s3`) ya elegido por `PROJECT_DOCUMENT_STORAGE_PROVIDER`, pero los archivos locales de mensajes quedan en una carpeta hermana `project-messages`, fuera del recurso estático de documentos. En S3 se guarda una clave privada y no se devuelve la URL directa. Si la transacción de base de datos se revierte, se intenta retirar cada archivo recién almacenado. Los mensajes quedan registrados en auditoría y evento de cambio del proyecto.

El canal en tiempo real implementado es polling por cursor; no se añadió SSE para evitar dos contratos de entrega distintos. El cliente puede consultar periódicamente con el último `nextCursor`.

Docker Compose monta un volumen privado en `/app/data/project-messages` para conservar los adjuntos tras recrear el contenedor. Los archivos que ya se perdieron en un contenedor anterior requieren volver a compartirse.

El detalle de un proyecto devuelve `members[].photoUrl` cuando el integrante activo tiene foto de perfil. El chat identifica al asesor activo por su rol y por el ID del autor. La vista previa descarga el adjunto mediante la misma ruta autenticada y admite PDF, imágenes, DOCX y XLSX.
