# Solicitud de acceso como postulante

Flyway V55 crea `auth.applicant_access_requests`. V56 guarda el historial de intentos y las decisiones de rechazo. Se admite una solicitud pendiente o aprobada por cuenta. Cada decisión registra quién y cuándo la tomó. La aprobación y la asignación de `APPLICANT` se guardan en una misma
transacción. Repetir el envío o la aprobación devuelve la solicitud existente.

| Método y ruta | Acceso | Respuesta |
|---|---|---|
| GET /v1/applicant-access/me | Invitado o Postulante | Solicitud propia o `data: null` |
| POST /v1/applicant-access/me | Invitado que aún no puede postular | Solicitud pendiente |
| GET /v1/applicant-access/requests | Administrador con `ROLE_ASSIGN` | Página de solicitudes pendientes, ordenada desde la más antigua. Parámetros `page` y `size`. |
| POST /v1/applicant-access/requests/{id}/approve | Administrador con `ROLE_ASSIGN` | Solicitud aprobada y rol Postulante asignado |
| POST /v1/applicant-access/requests/{id}/reject | Administrador con `ROLE_ASSIGN` | Solicitud rechazada. Cuerpo JSON `{"reason":"motivo"}` de hasta 500 caracteres. |

La API responde 403 si falta autorización. La aprobación devuelve un error de
negocio si la solicitud no existe o si la cuenta o el rol Postulante están
inactivos. Se mantiene el rol Invitado de origen. Las autoridades de la sesión
se actualizan con `GET /v1/auth/me` al detectar la aprobación.

En el frontend, el inicio de Invitado muestra el catálogo y permite enviar y
consultar la solicitud. El inicio de Postulante muestra convocatorias abiertas y
sus postulaciones recientes. La bandeja de Administrador se encuentra en
`/admin/users/applicant-access`, visible desde el menú lateral.

Verificado en PostgreSQL local con la migración V55 y en Playwright a 1440 y
390 px. Las verificaciones cubrieron el reenvío sin duplicados, el bloqueo de
aprobaciones desde Invitado y Administrador de Innovación, la aprobación por
Administrador y el cambio de inicio en la sesión del invitado.

Después de un rechazo, el invitado ve el motivo y puede presentar otra
solicitud. Las decisiones opuestas sobre una misma solicitud se rechazan. Los
avisos internos se emiten después de confirmar la transacción y respetan las
preferencias del centro de notificaciones. Los reciben Administradores con
`ROLE_ASSIGN` al llegar una solicitud y el solicitante al decidirla.

Invitado puede consultar `GET /v1/event-editions/{id}/applications/requirements`
con `EVENT_CATALOG_READ` para convocatorias y retos abiertos. El permiso de
creación sigue vigente para enviar postulaciones. La ruta
`GET /v1/event-editions/{id}/applications/open-challenges` permite elegir el reto
antes de consultar requisitos en una edición con varios retos.

La revisión de postulaciones avisa a las cuentas activas con rol `ADMIN` o
`INNOVATION_ADMIN` y permiso efectivo `APPLICATION_REVIEW`, independientemente de
su tipo de usuario.

El postulante puede corregir una postulación observada desde Mis postulaciones.
El formulario presenta la última observación. Puede guardar cambios y adjuntar
una versión corregida como `PROPOSAL` mediante el endpoint de documentos.
Se conservan los archivos previos y el reenvío se realiza por separado.

Verificación de V56 en PostgreSQL local y Playwright a 1440 y 390 px.
Se comprobó el ciclo solicitud → rechazo → reenvío → aprobación, la consulta
de requisitos desde Invitado, la recepción de avisos según rol y la corrección
con adjunto y reenvío desde Mis postulaciones. También pasaron las pruebas
selectivas de requisitos, carga de documentos y notificaciones.
