# Plataforma CDI de Tecsup · Backend

API REST para el Sistema de Gestión de Proyectos de Innovación de Tecsup. Gestiona el ciclo desde la convocatoria y la postulación hasta la formalización del proyecto, el seguimiento de hitos y la evaluación de entregables.

[Capturas](#capturas) · [Inicio rápido](#inicio-rápido) · [Arquitectura](#arquitectura) · [Referencia de la API](#swagger) · [Repositorio del frontend](https://github.com/pierdlcr2006/frontend-innovation-area)

## Capturas

Las capturas corresponden al frontend y muestran datos de demostración de dos flujos que respalda la API.

### Formalización de postulaciones

![Detalle administrativo de una postulación vinculada a un proyecto](docs/capturas/formalizacion.jpg)

La [conversión de una postulación aceptada](docs/application-project-conversion.md) registra su vínculo con el proyecto formalizado.

### Reportes de innovación

![Panel de reportes con filtros de fecha y sede, gráficos y opciones de exportación](docs/capturas/reportes.jpg)

## Inicio rápido

Con Docker y Docker Compose, ejecuta desde la raíz del repositorio:

```bash
docker compose up --build
```

- [API local](http://localhost:8080/api)
- [Swagger UI](http://localhost:8080/api/swagger-ui.html) con el perfil de desarrollo
- [Configuración y ejecución con Maven](#configuracion-local)

El servicio usa Java 21 y Spring Boot. PostgreSQL y Redis respaldan la operación, y Flyway aplica las migraciones del esquema al iniciar. La documentación técnica siguiente detalla los módulos, los contratos y las configuraciones disponibles.

## Stack

- Java 21
- Spring Boot 3.5.x
- Spring Security
- OAuth2 Client para Google
- JWT con `jjwt`
- PostgreSQL
- Redis
- Flyway
- Maven
- Springdoc OpenAPI / Swagger
- Docker y Docker Compose
- Spring AI Google GenAI
- Gemini Embedding 2
- PostgreSQL pgvector

## Arquitectura

El proyecto usa un **modular monolith** preparado para crecer por modulos sin convertirse en un monolito desordenado. Cada modulo debe respetar los boundaries de Clean Architecture y Hexagonal Architecture.

Modulos actuales:

```text
src/main/java/com/tecsup/edu/pe/innovationarea/modules
├── auth
│   ├── domain
│   ├── application
│   ├── infrastructure
│   └── presentation
├── users
│   ├── domain
│   ├── application
│   ├── infrastructure
│   └── presentation
├── projects
│   ├── domain
│   ├── application
│   ├── infrastructure
│   └── presentation
├── teams
│   ├── domain
│   ├── application
│   ├── infrastructure
│   └── presentation
├── events
│   ├── domain
│   ├── application
│   ├── infrastructure
│   └── presentation
├── applications
│   ├── domain
│   ├── application
│   ├── infrastructure
│   └── presentation
└── intelligence
    ├── domain
    ├── application
    ├── infrastructure
    └── presentation
```

### Domain

Ubicacion:

```text
modules/auth/domain
modules/users/domain
modules/projects/domain
modules/teams/domain
modules/events/domain
modules/applications/domain
```

En `auth`, responsable de reglas de negocio puras:

- `User`
- `Role`
- `Permission`
- `RefreshToken`
- `UserSession`
- value objects como `Email`, `UserId`, `RoleCode`, `PermissionCode`
- excepciones de dominio
- politicas como email institucional

En `users`, responsable de reglas de negocio de gestion institucional:

- `User`
- `UserRole`
- `UserProfile`
- `UserStatus`
- `UserType`
- `AuthProvider`
- value objects como `UserId`, `Email`, `PhoneNumber`, `CampusCode`, `CareerCode`, `AreaCode`
- validacion de transiciones de estado
- reglas de perfil institucional

En `projects`, responsable del ciclo de vida de proyectos de innovacion:

- `Project` como aggregate root
- `ProjectMember`
- `ProjectStage`
- `ProjectDocument`
- `ProjectEvaluation`
- `ProjectComment`
- `ProjectTimelineEvent`
- `InnovationLine`
- politicas de lifecycle, membresia, evaluacion y versionamiento

En `teams`, responsable de colaboracion institucional:

- `Team` como aggregate root
- miembros, invitaciones, proyectos asociados y actividad
- roles internos del equipo
- reglas de ownership y participacion

En `events`, responsable del calendario institucional de innovacion:

- `InnovationEvent`
- `EventEdition`
- `CallForApplications`
- `Challenge`
- tipos institucionales como `PITCH_COMPETITION` e `INNOVATION_CHALLENGE`
- periodos semestrales `MID_YEAR` y `END_YEAR`
- reglas de fechas, estados y convocatoria

En `applications`, responsable de postulaciones institucionales previas a proyectos:

- `ProjectApplication` como aggregate root
- `ApplicationMember` como relacion entre la postulacion y usuarios registrados del sistema
- `ApplicationDocument` para propuestas y anexos
- `ApplicationReview` para decisiones del area de innovacion
- origenes `OPEN_CALL`, `TEACHER_REFERRAL` y `CHALLENGE`
- estados `SUBMITTED`, `UNDER_REVIEW`, `PRE_SELECTED`, `ACCEPTED`, `REJECTED`, `WITHDRAWN` y `CONVERTED_TO_PROJECT`; `DRAFT` queda soportado por compatibilidad interna, pero el flujo REST actual crea postulaciones ya enviadas con documento
- [Conversión de postulaciones aceptadas en proyectos](docs/application-project-conversion.md).
- politica de lifecycle para evitar transiciones invalidas

En `intelligence`, responsable de asistencia IA sobre proyectos:

- sesiones de chat
- memoria conversacional
- fuentes de conocimiento vectorizadas
- chunks de proyectos
- fuentes trazables usadas por cada respuesta
- tipos de fuente como `INNOVATION_LINE`, `PROJECT_DOCUMENT`, `PROJECT_DOCUMENT_PDF_PAGE` y `PROJECT_TEAM_MEMBER`

Esta capa no debe depender de Spring, JPA, Redis, JWT ni HTTP.

### Application

Ubicacion:

```text
modules/auth/application
modules/users/application
modules/projects/application
modules/teams/application
modules/events/application
modules/applications/application
```

En `auth`, responsable de orquestar casos de uso:

- `LoginService`
- `RefreshTokenService`
- `LogoutService`
- `GetCurrentUserService`
- `GoogleOAuth2LoginService`
- `OAuth2ExchangeService`
- `RbacAuthorizationService`
- `ListPermissionsService`
- `CreateRoleService`
- `UpdateRoleService`
- `ChangeRoleStatusService`
- `DeleteRoleService`
- `UpdateRolePermissionsService`

En `users`, responsable de orquestar casos de uso:

- `CreateUserService`
- `UpdateUserService`
- `GetUserService`
- `SearchUsersService`
- `ChangeUserStatusService`
- `GetUserProfileService`
- `UpdateUserProfileService`
- `AssignRoleToUserService`
- `RemoveRoleFromUserService`

En `projects`, responsable de orquestar casos de uso:

- `CreateProjectService`
- `UpdateProjectService`
- `DeleteProjectService`
- `ChangeProjectStatusService`
- `SearchProjectsService`
- `AddProjectMemberService`
- `AssignProjectMentorService`
- `AddProjectStageService`
- `UploadProjectDocumentService`
- `AddProjectCommentService`
- `EvaluateProjectService`
- `AddProjectKpiService`

En `events`, responsable de orquestar casos de uso:

- `CreateInnovationEventService`
- `UpdateInnovationEventService`
- `ListInnovationEventsService`
- `CreateEventEditionService`
- `UpdateEventEditionService`
- `ListEventEditionsService`
- `CreateCallForApplicationsService`
- `ListCallsForApplicationsService`
- `CreateChallengeService`
- `ListChallengesService`

En `applications`, responsable de orquestar casos de uso:

- `CreateProjectApplicationService`, que valida evento, usuarios, docente si aplica, almacena el documento y envia la postulacion en una sola transaccion
- `ReviewProjectApplicationService`
- `WithdrawProjectApplicationService`
- `GetProjectApplicationService`
- `SearchProjectApplicationsService`
- `ListMyProjectApplicationsService`

En `intelligence`, responsable de orquestar casos de uso RAG:

- `StartApplicationIntelligenceChatService`
- `ListApplicationIntelligenceChatSessionsService`
- `ListApplicationIntelligenceChatMessagesService`
- `StreamApplicationIntelligenceChatService`
- `ReindexApplicationKnowledgeService`
- `ListApplicationKnowledgeChunksService`

Define puertos de entrada y salida:

```text
application/port/in
application/port/out
```

Los casos de uso dependen de interfaces, no de implementaciones tecnicas.

### Infrastructure

Ubicacion:

```text
modules/auth/infrastructure
modules/users/infrastructure
modules/projects/infrastructure
modules/teams/infrastructure
modules/events/infrastructure
modules/applications/infrastructure
```

Responsable de detalles tecnicos:

- JPA entities
- Spring Data repositories
- persistence adapters
- JWT provider y filter
- Spring Security config
- OAuth2 handlers
- Redis session store
- password encoder
- token hashing
- specifications para busqueda de usuarios
- adapters de roles, campus y auditoria futura
- persistence adapters de proyectos
- storage local de documentos por puerto
- adapters de lookup de usuarios/campus
- event publisher y audit adapters preparados para outbox/Kafka
- persistence adapters de eventos, ediciones, convocatorias y retos
- persistence adapters de postulaciones, miembros, documentos y revisiones
- storage local/S3 de documentos de postulacion por puerto propio
- adapters de lookup hacia usuarios y eventos para validar boundaries sin acoplar modulos
- Spring AI `ChatClient` para streaming
- adapter de embeddings Google GenAI / Gemini Embedding 2
- adapter JDBC sobre pgvector para retrieval semantico
- memoria de chat en PostgreSQL
- prompt provider desde YAML

Implementa los puertos definidos por application.

### Presentation

Ubicacion:

```text
modules/auth/presentation
modules/users/presentation
modules/projects/presentation
modules/teams/presentation
modules/events/presentation
modules/intelligence/presentation
```

Responsable de la API REST:

- controllers
- request DTOs
- response DTOs
- REST mappers

Los controllers son delgados. No usan repositories directamente y no contienen logica de negocio.

## Estructura Principal

```text
src/main/java/com/tecsup/edu/pe/innovationarea
├── InnovationAreaApplication.java
├── modules
│   ├── auth
│   │   ├── domain
│   │   ├── application
│   │   ├── infrastructure
│   │   └── presentation
│   ├── users
│   │   ├── domain
│   │   ├── application
│   │   ├── infrastructure
│   │   └── presentation
│   ├── projects
│   │   ├── domain
│   │   ├── application
│   │   ├── infrastructure
│   │   └── presentation
│   ├── teams
│   │   ├── domain
│   │   ├── application
│   │   ├── infrastructure
│   │   └── presentation
│   └── events
│       ├── domain
│       ├── application
│       ├── infrastructure
│       └── presentation
└── shared
    ├── config
    ├── exception
    └── response
```

## Endpoints

El backend corre con context path:

```text
/api
```

Endpoints disponibles:

```text
POST /api/v1/auth/login
POST /api/v1/auth/refresh
POST /api/v1/auth/logout
GET  /api/v1/auth/me
POST /api/v1/auth/oauth2/exchange
GET  /api/v1/auth/mfa/status
POST /api/v1/auth/mfa/setup
POST /api/v1/auth/mfa/setup/verify
POST /api/v1/auth/mfa/challenge/verify
POST /api/v1/auth/mfa/disable
POST /api/v1/auth/mfa/recovery-codes/regenerate
POST /api/v1/auth/password/forgot
POST /api/v1/auth/password/reset

GET  /api/v1/users/me
GET  /api/v1/access/permissions
```

Endpoints User Management:

```text
GET    /api/v1/users
POST   /api/v1/users
GET    /api/v1/users/{userId}
PUT    /api/v1/users/{userId}
PATCH  /api/v1/users/{userId}/status

GET    /api/v1/users/imports/template
POST   /api/v1/users/imports/validate
GET    /api/v1/users/imports/{batchId}
GET    /api/v1/users/imports/{batchId}/rows
POST   /api/v1/users/imports/{batchId}/confirm

GET    /api/v1/users/me/profile
PUT    /api/v1/users/me/profile

GET    /api/v1/users/{userId}/roles
POST   /api/v1/users/{userId}/roles
DELETE /api/v1/users/{userId}/roles/{roleCode}
```

Endpoints Innovation Projects:

```text
GET    /api/v1/projects
POST   /api/v1/projects
GET    /api/v1/projects/{projectId}
PUT    /api/v1/projects/{projectId}
DELETE /api/v1/projects/{projectId}
PATCH  /api/v1/projects/{projectId}/status

GET    /api/v1/projects/{projectId}/members
POST   /api/v1/projects/{projectId}/members
DELETE /api/v1/projects/{projectId}/members/{userId}
PUT    /api/v1/projects/{projectId}/mentor

GET    /api/v1/projects/{projectId}/stages
POST   /api/v1/projects/{projectId}/stages
PATCH  /api/v1/projects/{projectId}/stages/{stageId}/complete

GET    /api/v1/projects/{projectId}/documents
POST   /api/v1/projects/{projectId}/documents
POST   /api/v1/projects/{projectId}/documents/upload
DELETE /api/v1/projects/{projectId}/documents/{documentId}

GET    /api/v1/projects/{projectId}/comments
POST   /api/v1/projects/{projectId}/comments

GET    /api/v1/projects/{projectId}/evaluations
POST   /api/v1/projects/{projectId}/evaluations

GET    /api/v1/projects/{projectId}/kpis
POST   /api/v1/projects/{projectId}/kpis

GET    /api/v1/projects/{projectId}/timeline
GET    /api/v1/projects/{projectId}/team-candidates
GET    /api/v1/projects/innovation-lines
GET    /api/v1/mentors/me/projects
GET    /api/v1/mentors/me/dashboard
```

Para `TEACHER`, `GET /projects` fuerza `mentorId` al usuario autenticado y los detalles, hitos, comentarios, documentos, evaluaciones, indicadores y línea de tiempo solo se consultan mientras la mentoría esté activa. `GET /mentors/me/projects` devuelve un resumen con porcentaje de hitos completos, vencidos, próximos siete días, último feedback y equipo vinculado. `GET /mentors/me/dashboard` agrega proyectos activos, próximas entregas y alertas por hitos vencidos; `upcomingSessions` y `pendingEvaluations` son `null` y aparecen en `unavailableMetrics` hasta P2. El mentor activo puede completar un hito con `PROJECT_STAGE_COMPLETE`, sin adquirir permisos generales para modificar o evaluar proyectos.

Consulta el [contrato docente P1](docs/teacher-p1-contract.md) para asignaciones y el [contrato docente P2](docs/teacher-p2-contract.md) para sesiones, actas, documentos y revisión asistida.

Endpoints Teams & Collaboration:

```text
GET    /api/v1/teams
POST   /api/v1/teams
GET    /api/v1/teams/{teamId}
PUT    /api/v1/teams/{teamId}
DELETE /api/v1/teams/{teamId}

GET    /api/v1/teams/{teamId}/members
DELETE /api/v1/teams/{teamId}/members/{userId}
POST   /api/v1/teams/{teamId}/leave
PATCH  /api/v1/teams/{teamId}/members/{userId}/role

GET    /api/v1/teams/{teamId}/invitations
GET    /api/v1/teams/{teamId}/invitation-candidates
POST   /api/v1/teams/{teamId}/invitations
POST   /api/v1/teams/{teamId}/invitations/bulk
POST   /api/v1/teams/{teamId}/invitations/{invitationId}/cancel
POST   /api/v1/teams/invitations/{invitationId}/accept
POST   /api/v1/teams/invitations/{invitationId}/reject

GET    /api/v1/teams/{teamId}/projects
POST   /api/v1/teams/{teamId}/projects
DELETE /api/v1/teams/{teamId}/projects/{projectId}

GET    /api/v1/teams/{teamId}/activity
```

Endpoints Events Management:

```text
GET    /api/v1/events
POST   /api/v1/events

GET    /api/v1/event-editions

GET    /api/v1/events/{eventId}/editions
POST   /api/v1/events/{eventId}/editions
PATCH  /api/v1/events/{eventId}/editions/{editionId}/status

GET    /api/v1/event-editions/{editionId}/calls
POST   /api/v1/event-editions/{editionId}/calls
PATCH  /api/v1/event-editions/{editionId}/calls/{callId}/status

GET    /api/v1/event-editions/{editionId}/challenges
POST   /api/v1/event-editions/{editionId}/challenges
PATCH  /api/v1/event-editions/{editionId}/challenges/{challengeId}/status
```

El modulo `events` cubre el calendario institucional: `Pitch Competition`, `Innovation Challenge`, sus ediciones semestrales, convocatorias y retos. Las postulaciones de alumnos/docentes se reciben en el modulo `applications`, manteniendo `events` libre de logica de seleccion.

Endpoints Project Applications:

```text
GET    /api/v1/applications
POST   /api/v1/event-editions/{editionId}/applications/pitch-competition/open-call          multipart/form-data: application + file
POST   /api/v1/event-editions/{editionId}/applications/pitch-competition/teacher-referral   multipart/form-data: application + file
POST   /api/v1/event-editions/{editionId}/applications/innovation-challenge                 multipart/form-data: application + file
GET    /api/v1/applications/me
GET    /api/v1/applications/me/history?status=&page=0&size=20
GET    /api/v1/applications/referrals/me?status=&page=0&size=20
GET    /api/v1/applications/referrals/{applicationId}
GET    /api/v1/applications/me/{applicationId}
GET    /api/v1/event-editions/{editionId}/applications/me
GET    /api/v1/event-editions/{editionId}/applications/requirements?originType=OPEN_CALL|TEACHER_REFERRAL|CHALLENGE
GET    /api/v1/event-editions/{editionId}/applications/member-candidates
GET    /api/v1/applications/{applicationId}
PATCH  /api/v1/applications/{applicationId}
POST   /api/v1/applications/{applicationId}/resubmit                              reenvio tras observacion
DELETE /api/v1/applications/{applicationId}                                             retiro logico
POST   /api/v1/applications/{applicationId}/documents                               multipart/form-data: documentType + file

POST   /api/v1/applications/{applicationId}/review
POST   /api/v1/applications/{applicationId}/withdraw
```

El endpoint de requisitos devuelve `callDescription`, `callRules`, `callRequirements`, fechas y tamaño máximo del registro administrativo asociado. Para retos devuelve el problema y resultado esperado del reto seleccionado. La política de adjuntos se informa en `documentRequirements`. No requiere migración.


El modulo `applications` recibe propuestas antes de que existan como proyectos formales. Toda postulacion debe estar asociada a una `EventEdition` abierta y debe enviarse con su documento de propuesta en el mismo request. El tipo de postulacion no se envia como campo libre: lo define el endpoint usado, y el backend igual valida contra `events` para evitar cruces incorrectos.

```text
Pitch Competition abierto -> OPEN_CALL + editionId(path) -> backend resuelve call activo -> SUBMITTED -> UNDER_REVIEW -> ACCEPTED/REJECTED
Pitch Competition referido -> TEACHER_REFERRAL + editionId(path) -> SUBMITTED -> UNDER_REVIEW/OBSERVED/PRE_SELECTED -> ACCEPTED/REJECTED
Innovation Challenge -> CHALLENGE + editionId(path) -> backend resuelve challenge activo -> SUBMITTED -> UNDER_REVIEW -> ACCEPTED/REJECTED
```

Reglas principales:

- `{editionId}` es obligatorio en el path de toda API de creacion de postulacion.
- El body `application` no recibe `eventEditionId`; contiene solo datos propios de la propuesta.
- `/pitch-competition/open-call` fija internamente `OPEN_CALL`, solo acepta ediciones `PITCH_COMPETITION` y resuelve automaticamente la convocatoria abierta/vigente de esa edicion.
- `/pitch-competition/teacher-referral` fija internamente `TEACHER_REFERRAL`, solo acepta ediciones `PITCH_COMPETITION`, no usa convocatoria ni reto, y el usuario autenticado debe ser docente (`user_type = TEACHER` o rol `TEACHER`).
- `/innovation-challenge` fija internamente `CHALLENGE`, solo acepta ediciones `INNOVATION_CHALLENGE` y resuelve automaticamente el reto abierto de esa edicion.
- Cada `EventEdition` puede tener como maximo una sola convocatoria (`Call`). Si se intenta crear una segunda convocatoria para la misma edicion, el backend responde `EVENT_CALL_ALREADY_EXISTS`.
- `callId` no forma parte del request de creacion y se resuelve desde `events`. En Innovation Challenge, `challengeId` solo se envia cuando hay varios retos abiertos; `innovationLineCode` se copia automaticamente del reto seleccionado.
- `GET .../requirements` permite validar antes del envio la modalidad, duplicados activos, convocatoria/reto, reglas, requisitos, maximo de integrantes y formatos documentales. Su respuesta enriquecida esta pensada para el formulario multi-step.
- El archivo inicial enviado en `file` se registra como `PROPOSAL`: admite PDF o DOCX y un maximo de 10 MB. El backend contrasta extension y MIME.
- `POST .../{applicationId}/documents` agrega documentos a una postulacion propia editable. `ANNEX` admite PDF, DOCX o XLSX; `EVIDENCE` admite PDF, PNG o JPEG; todos con limite de 10 MB. La propuesta inicial no se reemplaza por este endpoint.
- El numero de integrantes, incluyendo al postulante autenticado, no puede superar `maxTeamSize` de la convocatoria.
- Para postulaciones propias de participante (`OPEN_CALL` y `CHALLENGE`), el backend bloquea una nueva postulacion a la misma edicion si el usuario ya tiene una postulacion activa en `DRAFT`, `SUBMITTED`, `UNDER_REVIEW`, `PRE_SELECTED`, `ACCEPTED` o `CONVERTED_TO_PROJECT`. El error de negocio es `APPLICATION_ALREADY_EXISTS`. No se aplica a `TEACHER_REFERRAL` porque un docente puede referir mas de un equipo.
- El alta de postulaciones por convocatoria abierta o reto acepta `teamId` opcional en la parte JSON. El postulante debe liderar un equipo activo y todavía disponible para vincular. El servidor toma sus integrantes activos, aplica el máximo de la convocatoria y guarda la relación existente de Teams en la misma transacción. Un equipo indisponible responde con `APPLICATION_TEAM_UNAVAILABLE`; combinar `teamId` con una lista manual responde con `APPLICATION_TEAM_SELECTION_INVALID`. La edición conserva el vínculo establecido al postular. No se requiere migración.
- `GET /api/v1/event-editions/{editionId}/applications/me` permite al frontend saber si el usuario autenticado ya tiene una postulacion para esa edicion. Si existe, devuelve el resumen con su `status` y `teamId` si ya tiene un equipo vinculado; si no existe, `data` llega como `null`.
- `GET /api/v1/event-editions/{editionId}/applications/member-candidates` permite buscar usuarios elegibles para agregarlos como integrantes antes de enviar la postulacion. Solo devuelve usuarios `ACTIVE` de tipo `STUDENT`, excluye al usuario autenticado y bloquea usuarios con roles administrativos o docentes (`ADMIN`, `INNOVATION_ADMIN`, `COORDINATOR`, `TEACHER`). Soporta `q`, `campusCode`, `careerCode`, `page`, `size` y `sort`.
- `PATCH /api/v1/applications/{applicationId}` permite corregir una postulacion propia o referida en `SUBMITTED` u `OBSERVED`. En `OBSERVED`, el referente o postulante debe corregir antes de reenviar. Fuera de esos estados, el dominio responde `APPLICATION_NOT_EDITABLE`.
- La edicion vuelve a validar que todos los integrantes esten activos y que el equipo, incluido el postulante, no supere `maxTeamSize` de la convocatoria.
- `DELETE /api/v1/applications/{applicationId}` realiza un retiro logico: cambia `SUBMITTED` a `WITHDRAWN` y conserva propuesta, integrantes, documentos y fechas. `POST .../withdraw` se mantiene como alias compatible. Una postulacion en revision o cerrada no puede retirarse.
- `GET /api/v1/applications/me/history` devuelve historial paginado y permite filtrar por `status`. Cada fila incluye nombres de evento, edicion, convocatoria o reto, nombre del postulante, conteos y `availableActions` para que la tabla habilite acciones sin duplicar reglas de estado.
- `GET /api/v1/applications/referrals/me` entrega solo referidos del docente autenticado, con el mismo formato paginado y `availableActions`; `GET /api/v1/applications/referrals/{applicationId}` incluye integrantes, documentos y revisiones y oculta los referidos ajenos con `404`. El rol `TEACHER` no recibe `APPLICATION_REVIEW` ni acceso al listado institucional.
- `GET /api/v1/applications` es el listado de revision para personal con `APPLICATION_REVIEW`; combina `q`, `status`, `originType`, `eventEditionId`, `callId`, `challengeId`, `campusCode`, `innovationLineCode`, `page` y `size`. La busqueda textual considera titulo, solucion y nombre del postulante.
- `POST /api/v1/applications/{applicationId}/review` registra transiciones y observaciones. La decision `OBSERVED` exige comentario, queda en el historial y se notifica por correo y en el centro de avisos al postulante y, si es distinto, al docente referente despues del commit.
- Una postulacion observada admite correccion de campos o nuevos documentos. `POST /api/v1/applications/{applicationId}/resubmit` la devuelve a `SUBMITTED` solo tras un cambio del postulante posterior a la ultima observacion; revalida integrantes activos y maximo del equipo.
- En la referencia docente, `members[0]` es el estudiante lider/postulante; el docente autenticado queda como referente, no como integrante. Se evita una segunda postulacion activa del estudiante para la misma edicion.

Sprint S-10 - lineas y equipos:

- `GET /api/v1/projects/innovation-lines` lista lineas activas con fechas; `POST` crea una linea y `PUT /api/v1/projects/innovation-lines/{lineId}` modifica nombre, descripcion y vigencia sin cambiar el codigo ya referenciado.
- `POST /api/v1/applications/{applicationId}/team` crea de forma idempotente un equipo ligado a una postulacion enviada. El postulante es propietario; cada otro integrante recibe una invitacion de 14 dias y solo se vuelve miembro al aceptar. La operacion usa una transaccion y bloqueo por postulacion para evitar duplicados concurrentes.
- `GET /api/v1/teams/{teamId}/grouping-suggestions?careerCode=...&areaCode=...&limit=20` propone estudiantes activos que no son integrantes ni tienen invitacion pendiente. Ordena por afinidad: misma sede (50), carrera solicitada (30) y area solicitada (20). Solo el propietario puede consultar; no incorpora ni invita automaticamente.

Sprint S-11 - seguimiento de equipos:

- `GET /api/v1/teams/{teamId}/timeline?page=0&size=20&type=MEMBER_INVITED` devuelve actividad paginada y ordenada por fecha. `GET /api/v1/teams/{teamId}/members/{userId}/history` filtra acciones donde el estudiante fue actor o usuario afectado.
- Cada nueva participacion de equipo registra `targetUserId` cuando la accion afecta a un integrante; los registros anteriores conservan ese campo nulo. El detalle y la linea de tiempo lo devuelven para facilitar la interfaz.
- Un filtro audita automaticamente operaciones `POST`, `PUT`, `PATCH` y `DELETE` del modulo de equipos, incluyendo creacion desde postulacion. Guarda actor, metodo, ruta, estado, duracion y fecha; nunca guarda cuerpos de solicitud. La auditoria de peticiones complementa el historial de dominio y un fallo de escritura de auditoria no invalida la operacion principal.
- La gestion de un equipo exige ser propietario o copropietario ademas del permiso global correspondiente; los cambios de rol y la concesion de roles de propietario exigen propietario. No se permite retirar ni degradar al ultimo propietario. El historial solo lo consultan integrantes historicos y administradores.

Mientras una postulacion esta en revision, sus integrantes viven como `ApplicationMember`, pero solo como relacion `applicationId + userId`. Los nombres, correos, DNI, celular, sede y carrera pertenecen a `User Management`, que sigue siendo la fuente oficial de datos personales. El usuario autenticado que crea la postulacion queda asociado automaticamente como postulante/lider implicito de negocio; no se maneja un rol interno dentro de la postulacion. El modulo `teams` entra despues: cuando una postulacion aceptada se convierta a proyecto, se debera crear/asociar un `Team` y asignar ahi los roles colaborativos formales como `OWNER`, `MEMBER` o `MENTOR`.

Flujo recomendado para el frontend:

```text
1. Seleccionar la edicion y consultar `GET .../requirements?originType=...` para construir los pasos y mostrar las reglas vigentes.
2. Buscar integrantes elegibles con `GET /api/v1/event-editions/{editionId}/applications/member-candidates?q=...` y respetar `maxTeamSize`.
3. Verificar que los perfiles devueltos tengan DNI, celular, carrera y sede completos.
4. Consultar `GET /api/v1/event-editions/{editionId}/applications/me` para decidir si muestra `Postular`, `Ver postulacion`, `En revision`, `Aceptada`, `Rechazada` o `Retirada`.
5. Si es elegible, enviar el endpoint especifico como multipart con `application` JSON y `file` propuesta.
6. El backend vuelve a validar edicion, convocatoria/reto, equipo, duplicados y documento para evitar que el cliente omita reglas.
7. Consultar el expediente propio con `GET /api/v1/applications/me/{applicationId}` y adjuntar anexos/evidencias con `POST /api/v1/applications/{applicationId}/documents` mientras siga editable.
8. Si la postulacion sigue en `SUBMITTED`, el frontend puede mostrar `Editar postulacion`. Cuando el area la marca `UNDER_REVIEW`, la edicion queda bloqueada.
```

Los documentos de postulacion y proyectos tienen adaptadores independientes, pero
comparten un unico selector de proveedor. En `dev`, agregue una sola linea al
`.env` de la raiz o defina la misma variable en el sistema:

```env
DOCUMENT_STORAGE_PROVIDER=local
```

Cambie unicamente el valor a `s3` para usar S3 en ambos modulos. En `dev`,
`local` es el valor predeterminado. Al arrancar desde la raiz del repositorio,
el backend lee solo `DOCUMENT_STORAGE_PROVIDER` del `.env`; una variable del
sistema tiene prioridad y el resto del `.env` no se importa a Spring.
Docker Compose tambien lee ese `.env` y pasa la variable al contenedor.

En modo local los archivos se guardan en `./data/project-documents` y
`./data/application-documents` (o en los volumenes `/app/data/...` de Docker).
Los directorios se crean al subir el primer archivo. Para S3 tambien se
requieren credenciales AWS y los buckets `PROJECT_DOCUMENT_S3_BUCKET` y
`APPLICATION_DOCUMENT_S3_BUCKET`. Si falla el proveedor seleccionado, la
subida devuelve error; nunca cambia silenciosamente al otro destino.
Al ejecutar con Maven, los buckets y las credenciales AWS deben estar en el
entorno del proceso; Docker Compose si los toma del `.env` y los pasa al backend.

Permisos principales:

```text
APPLICATION_CREATE
APPLICATION_READ_OWN
APPLICATION_UPDATE_OWN
APPLICATION_SUBMIT
APPLICATION_REVIEW
APPLICATION_ACCEPT
APPLICATION_REJECT
APPLICATION_CONVERT_TO_PROJECT
```

Endpoints internos de Spring Security OAuth2:

```text
GET /api/oauth2/authorization/google
GET /api/login/oauth2/code/google
```

Estos endpoints OAuth2 no aparecen como controllers en Swagger porque los registra Spring Security.

## Swagger

En profile `dev`, Swagger esta habilitado.

URL:

```text
http://localhost:8080/api/swagger-ui.html
```

OpenAPI JSON:

```text
http://localhost:8080/api/v3/api-docs
```

Grupos disponibles:

```text
auth-access-management
user-management
innovation-projects
teams-collaboration
events-management
```

Acceso directo al grupo User Management:

```text
http://localhost:8080/api/swagger-ui/index.html?urls.primaryName=user-management
```

Acceso directo al grupo Innovation Projects:

```text
http://localhost:8080/api/swagger-ui/index.html?urls.primaryName=innovation-projects
```

Acceso directo al grupo Events Management:

```text
http://localhost:8080/api/swagger-ui/index.html?urls.primaryName=events-management
```

OpenAPI JSON del grupo:

```text
http://localhost:8080/api/v3/api-docs/user-management
```

OpenAPI JSON del grupo Innovation Projects:

```text
http://localhost:8080/api/v3/api-docs/innovation-projects
```

OpenAPI JSON del grupo Events Management:

```text
http://localhost:8080/api/v3/api-docs/events-management
```

En produccion, Swagger esta deshabilitado por defecto. Para habilitarlo:

```bash
SWAGGER_ENABLED=true
```

## Base de Datos y Migraciones

Flyway ejecuta automaticamente las migraciones al arrancar la aplicacion.

Ubicacion:

```text
src/main/resources/db/migration
```

Migraciones actuales:

```text
V1__create_auth_schema.sql
V2__create_users_table.sql
V3__create_roles_permissions_tables.sql
V4__create_refresh_tokens_table.sql
V5__seed_default_roles_permissions.sql
V6__create_auth_indexes.sql
V7__extend_users_profile_fields.sql
V8__create_user_management_indexes.sql
V9__add_admin_role.sql
V10__create_projects_schema_tables.sql
V11__seed_projects_catalog_permissions.sql
V12__create_teams_schema_tables.sql
V13__seed_teams_permissions.sql
V14__seed_project_catalog_manage_permission.sql
V15__add_project_schedule_dates.sql
V16__create_events_schema_tables.sql
V17__seed_events_permissions.sql
```

Flyway registra las migraciones aplicadas en:

```text
flyway_schema_history
```

Importante: una migracion solo se ejecuta una vez por base de datos.

## Seed Inicial

El seed inicial se ejecuta automaticamente con:

```text
V5__seed_default_roles_permissions.sql
```

Crea roles, permisos, relaciones RBAC y un usuario administrador.

Usuario inicial:

```text
email: admin@tecsup.edu.pe
password: ChangeMe123!
role: ADMIN
```

Este usuario es solo para desarrollo. En un entorno real se debe cambiar la clave inicial o reemplazar el mecanismo por provisioning seguro.

## RBAC

El modelo usa roles como agrupadores y permisos para autorizacion fina.

Tablas principales:

```text
auth.users
auth.roles
auth.permissions
auth.user_roles
auth.role_permissions
```

Roles institucionales después de V54:

```text
ADMIN
INNOVATION_ADMIN
TEACHER
STUDENT
APPLICANT
GUEST
```

Ejemplo de autorizacion:

```java
@PreAuthorize("hasAuthority('ROLE_READ')")
```

Permisos usados por User Management:

```text
USER_READ
USER_CREATE
USER_UPDATE
USER_DISABLE
ROLE_READ
ROLE_ASSIGN
```

### Gestion de Roles y Permisos

El modulo **Auth & Access Management** permite administrar roles institucionales sin exponer entidades internas ni mezclar responsabilidades con User Management.

Endpoints principales:

```http
GET    /api/v1/access/permissions
GET    /api/v1/access/roles
GET    /api/v1/access/roles/{roleCode}
POST   /api/v1/access/roles
PUT    /api/v1/access/roles/{roleCode}
PATCH  /api/v1/access/roles/{roleCode}/status
DELETE /api/v1/access/roles/{roleCode}
PUT    /api/v1/access/roles/{roleCode}/permissions
```

Reglas enterprise aplicadas:

- Los roles se crean activos y con al menos un permiso activo.
- El codigo del rol es inmutable; solo se editan nombre y descripcion.
- `ADMIN` no puede ser eliminado, desactivado ni modificar sus permisos desde API.
- `DELETE /roles/{roleCode}` realiza borrado logico: `active = false`.
- No se eliminan fisicamente relaciones historicas en `auth.user_roles` ni `auth.role_permissions`.
- Si un rol es el unico rol activo de uno o mas usuarios activos, la desactivacion/eliminacion se bloquea.
- Si el usuario tiene otros roles activos, la desactivacion procede y el usuario pierde solo los permisos efectivos de ese rol.
- Al desactivar/eliminar un rol o reemplazar sus permisos, se revocan refresh tokens y sesiones Redis de usuarios activos afectados para que no conserven permisos antiguos en JWT.

Ejemplo de creacion:

```json
{
  "code": "PROJECT_REVIEWER",
  "name": "Revisor de Proyectos",
  "description": "Rol para revisar postulaciones y proyectos de innovacion.",
  "permissions": [
    "APPLICATION_REVIEW",
    "APPLICATION_READ"
  ]
}
```

Para asignar el rol creado a un usuario se usan los endpoints de **User Roles**:

```http
GET    /api/v1/users/{userId}/roles
POST   /api/v1/users/{userId}/roles
DELETE /api/v1/users/{userId}/roles/{roleCode}
```

Importante: los permisos efectivos se calculan desde roles activos. Si un rol asignado queda inactivo, deja de aportar permisos al usuario.
Si el usuario tenia una sesion activa y su rol/permisos fueron modificados, debera autenticarse nuevamente.

Permisos usados por Innovation Projects:

```text
PROJECT_READ
PROJECT_CREATE
PROJECT_UPDATE
PROJECT_DELETE
PROJECT_SUBMIT
PROJECT_REVIEW
PROJECT_APPROVE
PROJECT_REJECT
PROJECT_ARCHIVE
PROJECT_MEMBER_MANAGE
PROJECT_DOCUMENT_MANAGE
PROJECT_COMMENT_CREATE
PROJECT_EVALUATE
PROJECT_KPI_READ
PROJECT_KPI_MANAGE
PROJECT_TIMELINE_READ
PROJECT_CATALOG_MANAGE
```

Permisos usados por Events Management:

```text
EVENT_READ
EVENT_MANAGE
CALL_READ
CALL_MANAGE
CHALLENGE_READ
CHALLENGE_MANAGE
```

## Login Local

Endpoint:

```text
POST /api/v1/auth/login
```

Request:

```json
{
  "email": "admin@tecsup.edu.pe",
  "password": "ChangeMe123!"
}
```

Response:

```json
{
  "success": true,
  "data": {
    "accessToken": "jwt",
    "refreshToken": "opaque-refresh-token",
    "tokenType": "Bearer",
    "expiresIn": 900,
    "user": {
      "id": "uuid",
      "email": "admin@tecsup.edu.pe",
      "fullName": "Innovation Area Administrator",
      "roles": ["ADMIN"],
      "permissions": ["USER_READ", "ROLE_READ"]
    }
  }
}
```

Para endpoints protegidos:

```text
Authorization: Bearer <accessToken>
```

## Refresh Token

Endpoint:

```text
POST /api/v1/auth/refresh
```

Request:

```json
{
  "refreshToken": "opaque-refresh-token"
}
```

El refresh token es opaco, se almacena hasheado en PostgreSQL y se rota en cada renovacion.

## Logout

Endpoint:

```text
POST /api/v1/auth/logout
```

Requiere access token.

Request:

```json
{
  "refreshToken": "opaque-refresh-token"
}
```

El logout revoca la sesion en Redis y los refresh tokens asociados a la sesion.

## Current User

Endpoints equivalentes:

```text
GET /api/v1/auth/me
GET /api/v1/users/me
```

Requieren:

```text
Authorization: Bearer <accessToken>
```

## User Management

El modulo **User Management** administra usuarios institucionales. No maneja login, JWT, refresh tokens, OAuth2 ni sesiones tecnicas. Esas responsabilidades pertenecen a Auth.

Responsabilidades:

- crear usuarios institucionales
- actualizar datos personales e institucionales
- consultar usuarios
- busqueda y paginacion
- cambio de estado
- perfil propio
- asignacion y remocion de roles
- preparacion para auditoria futura
- preparacion multi-campus

Ubicacion:

```text
src/main/java/com/tecsup/edu/pe/innovationarea/modules/users
```

Estructura:

```text
modules/users
├── domain
│   ├── model
│   ├── valueobject
│   ├── exception
│   └── service
├── application
│   ├── port
│   │   ├── in
│   │   └── out
│   ├── usecase
│   ├── dto
│   └── mapper
├── infrastructure
│   ├── persistence
│   ├── audit
│   ├── auth
│   ├── campus
│   └── policy
└── presentation
    └── rest
```

### Entidad User Management

Campos principales:

```text
id
firstName
lastName
institutionalEmail
personalEmail
dni
phone
photoUrl
campusCode
careerCode
areaCode
userType
status
provider
roles
permissions derivadas
createdAt
updatedAt
lastLoginAt
```

Tipos de usuario:

```text
STUDENT
TEACHER
ADMIN
STAFF
COORDINATOR
```

Estados:

```text
ACTIVE
INACTIVE
DISABLED
PENDING
```

Providers:

```text
LOCAL
GOOGLE
```

### Relacion Con Auth

User Management reutiliza de forma controlada la tabla:

```text
auth.users
```

pero no maneja credenciales ni tokens.

La frontera conceptual es:

```text
Auth:
- login
- OAuth2
- JWT
- refresh tokens
- sesiones Redis

Users:
- perfil
- busqueda
- estado institucional
- tipo de usuario
- roles asignados
```

### Clasificacion De Autenticacion Al Crear Usuarios

`POST /api/v1/users` no recibe ni genera una contrasena visible para el administrador.
El backend clasifica automaticamente el proveedor de autenticacion usando los dominios configurados:

```yaml
auth:
  allowed-email-domains: ${AUTH_ALLOWED_EMAIL_DOMAINS:tecsup.edu.pe,tecsup.pe}
```

Reglas:

- Si el correo principal pertenece a un dominio permitido, el usuario queda como `provider = GOOGLE`, sin password local, y se autentica por Google OAuth2.
- Si el correo principal no pertenece a un dominio permitido, el usuario queda como `provider = LOCAL`, `status = PENDING`, sin password inicial, y se envia un correo para crear contrasena.
- El campo `provider` del request queda solo por compatibilidad; la decision real la toma el backend por dominio.
- Para usuarios `LOCAL/PENDING`, el link del correo usa el mismo frontend configurado en `FRONTEND_PASSWORD_RESET_URL`.
- Cuando el usuario define su primera contrasena con `POST /api/v1/auth/password/reset`, pasa a `ACTIVE`.
- `PENDING` es un estado tecnico de activacion inicial. No se asigna desde el endpoint administrativo de cambio de estado; la API solo permite `ACTIVE`, `INACTIVE` y `DISABLED`.
- Si un usuario activo pasa a `INACTIVE` o `DISABLED`, el backend revoca sus refresh tokens y sesiones Redis para cortar el acceso vigente.

En dev, si `AUTH_ALLOWED_EMAIL_DOMAINS` incluye `gmail.com`, un correo Gmail sera tratado como Google. Para probar usuario local, usa un dominio no incluido o ajusta esa variable.

Los roles se asignan mediante puertos:

```text
RoleLookupPort
UserRoleRepositoryPort
```

Los controllers de User Management no usan repositories directamente.

### Importacion Masiva De Usuarios

La importacion masiva pertenece a **User Management** y usa Excel `.xlsx` como formato oficial. No se aceptan contrasenas ni `provider` en la plantilla; el backend aplica las mismas reglas de creacion individual:

- Dominio permitido en `AUTH_ALLOWED_EMAIL_DOMAINS`: usuario `GOOGLE`, sin password local.
- Dominio externo: usuario `LOCAL/PENDING`, sin password inicial, con correo de activacion encolado.
- `PENDING` no se envia en la plantilla ni se asigna manualmente.

Endpoints:

```http
GET  /api/v1/users/imports/template
POST /api/v1/users/imports/validate
GET  /api/v1/users/imports/{batchId}
GET  /api/v1/users/imports/{batchId}/rows
POST /api/v1/users/imports/{batchId}/confirm
```

Permisos:

```text
USER_IMPORT_TEMPLATE
USER_IMPORT_VALIDATE
USER_IMPORT_READ
USER_IMPORT_CONFIRM
```

Flujo frontend recomendado:

```text
1. Admin descarga GET /api/v1/users/imports/template.
2. Admin llena el Excel.
3. Front sube multipart POST /api/v1/users/imports/validate con part file.
4. Backend valida estructura, duplicados, campos y correos existentes; no crea usuarios.
5. Front muestra resumen y errores por fila usando GET /api/v1/users/imports/{batchId}/rows.
6. Si no hay errores, admin confirma POST /api/v1/users/imports/{batchId}/confirm.
7. Backend responde 202 con status PROCESSING.
8. El procesador asincrono crea usuarios.
9. Las activaciones de usuarios LOCAL/PENDING se registran en outbox.
10. El scheduler envia correos de activacion en segundo plano.
```

Columnas exactas de la hoja `usuarios`:

```text
firstName
lastName
institutionalEmail
personalEmail
dni
phone
campusCode
careerCode
areaCode
userType
status
```

Valores permitidos:

```text
userType = STUDENT | TEACHER | ADMIN | STAFF | COORDINATOR
status   = ACTIVE | INACTIVE | DISABLED
campus   = LIMA para el MVP
```

Validaciones principales:

- `firstName`, `lastName`, `institutionalEmail`, `campusCode` y `userType` son obligatorios.
- `institutionalEmail` debe ser unico dentro del archivo y no existir en base de datos.
- `dni`, si se envia, debe tener exactamente 8 digitos.
- `phone`, si se envia, debe tener exactamente 9 digitos.
- Archivo maximo por defecto: `5MB`.
- Filas maximas por defecto: `1000`.

Estados del batch:

```text
VALIDATED
PROCESSING
COMPLETED
COMPLETED_WITH_ERRORS
FAILED
```

La plantilla no vive como binario en el repositorio. Se genera en runtime desde:

```text
modules/users/infrastructure/imports/excel/ApachePoiUserImportTemplateAdapter
```

Esto mantiene versionable la estructura de columnas y evita almacenar archivos `.xlsx` estaticos.

Variables:

```bash
USER_IMPORT_MAX_FILE_SIZE=5MB
USER_IMPORT_MAX_ROWS=1000
USER_IMPORT_OUTBOX_BATCH_SIZE=25
USER_IMPORT_OUTBOX_MAX_ATTEMPTS=5
USER_IMPORT_OUTBOX_FIXED_DELAY_MS=10000
USER_IMPORT_OUTBOX_ENABLED=true
```

### Crear Usuario

Endpoint:

```text
POST /api/v1/users
```

Permiso requerido:

```text
USER_CREATE
```

Request:

```json
{
  "firstName": "Piero",
  "lastName": "Delacruz",
  "institutionalEmail": "piero@tecsup.edu.pe",
  "personalEmail": "piero@gmail.com",
  "dni": "12345678",
  "phone": "999999999",
  "photoUrl": "https://example.com/photo.png",
  "campusCode": "LIMA",
  "careerCode": "SOFTWARE",
  "areaCode": "INNOVATION",
  "userType": "STUDENT",
  "status": "ACTIVE",
  "provider": "GOOGLE"
}
```

`dni` es parte del perfil institucional administrado por User Management. Debe tener exactamente 8 digitos. `phone` representa celular peruano y debe tener exactamente 9 digitos, sin prefijo, espacios ni simbolos. La base de datos permite `dni` nullable para usuarios antiguos u OAuth creados antes de completar perfil, pero para postulaciones los integrantes deben existir previamente como usuarios activos del sistema; Applications no duplica DNI ni celular en `application_members`.

Ejemplo con correo institucional permitido:

```json
{
  "institutionalEmail": "piero@tecsup.edu.pe",
  "status": "ACTIVE",
  "provider": "GOOGLE"
}
```

Resultado:

```text
provider = GOOGLE
status = ACTIVE
passwordHash = null
login esperado = Google OAuth2
```

Ejemplo con correo externo/local:

```json
{
  "institutionalEmail": "mentor.extern@example.com",
  "status": "ACTIVE",
  "provider": "GOOGLE"
}
```

Resultado real:

```text
provider = LOCAL
status = PENDING
passwordHash = null
login esperado = crear contrasena desde correo de activacion
```

El usuario local recibe un link hacia:

```text
${FRONTEND_PASSWORD_RESET_URL}?token=<token>
```

El frontend muestra una vista para definir contrasena y luego llama:

```http
POST /api/v1/auth/password/reset
```

con:

```json
{
  "token": "<token>",
  "newPassword": "NuevaClave123"
}
```

Response:

```json
{
  "success": true,
  "data": {
    "id": "uuid",
    "firstName": "Piero",
    "lastName": "Delacruz",
    "fullName": "Piero Delacruz",
    "institutionalEmail": "piero@tecsup.edu.pe",
    "campusCode": "LIMA",
    "userType": "STUDENT",
    "status": "ACTIVE",
    "provider": "GOOGLE",
    "roles": [],
    "permissions": []
  }
}
```

### Buscar Usuarios

Endpoint:

```text
GET /api/v1/users
```

Permiso requerido:

```text
USER_READ
```

Query params:

```text
search
userType
status
campusCode
careerCode
areaCode
roleCode
page
size
sort
```

Ejemplo:

```bash
curl "http://localhost:8080/api/v1/users?search=piero&campusCode=LIMA&page=0&size=20&sort=lastName,asc" \
  -H "Authorization: Bearer <accessToken>"
```

Response paginado:

```json
{
  "success": true,
  "data": {
    "content": [],
    "page": 0,
    "size": 20,
    "totalElements": 0,
    "totalPages": 0,
    "first": true,
    "last": true
  }
}
```

### Obtener Usuario Por ID

```text
GET /api/v1/users/{userId}
```

Permiso requerido:

```text
USER_READ
```

### Actualizar Usuario

```text
PUT /api/v1/users/{userId}
```

Permiso requerido:

```text
USER_UPDATE
```

### Cambiar Estado

```text
PATCH /api/v1/users/{userId}/status
```

Permiso requerido:

```text
USER_UPDATE o USER_DISABLE
```

Request:

```json
{
  "status": "DISABLED"
}
```

### Perfil Propio

```text
GET /api/v1/users/me/profile
PUT /api/v1/users/me/profile
```

Requiere usuario autenticado.

La consulta devuelve los datos personales e institucionales, roles activos, permisos efectivos,
proveedor de autenticacion y fechas relevantes de la cuenta.

El participante solo puede editar sus datos personales:

```json
{
  "firstName": "Piero",
  "lastName": "De la Cruz",
  "personalEmail": "piero.personal@gmail.com",
  "phone": "987654321",
  "photoUrl": "https://cdn.tecsup.edu.pe/perfiles/piero.jpg"
}
```

El correo institucional, DNI, sede, carrera, area, tipo de usuario, estado, proveedor y roles son
datos institucionales de solo lectura. Para modificarlos se deben usar los endpoints administrativos
con los permisos correspondientes.

### Roles Del Usuario

Listar roles:

```text
GET /api/v1/users/{userId}/roles
```

Permiso requerido:

```text
USER_READ o ROLE_READ
```

Asignar rol:

```text
POST /api/v1/users/{userId}/roles
```

Permiso requerido:

```text
ROLE_ASSIGN
```

Request:

```json
{
  "roleCode": "ADMIN"
}
```

Remover rol:

```text
DELETE /api/v1/users/{userId}/roles/{roleCode}
```

Permiso requerido:

```text
ROLE_ASSIGN
```

### Campus

Para el MVP, la validacion de campus esta desacoplada por puerto:

```text
CampusLookupPort
```

Implementacion actual:

```text
StaticCampusLookupAdapter
```

Actualmente puede restringirse a `LIMA` para el MVP y luego cambiarse por un adapter contra base de datos o API institucional sin tocar los casos de uso.

### Auditoria Futura

User Management ya define:

```text
UserAuditPort
```

Implementacion actual:

```text
NoOpUserAuditAdapter
```

Eventos preparados:

```text
USER_CREATED
USER_UPDATED
USER_STATUS_CHANGED
USER_ROLE_ASSIGNED
USER_ROLE_REMOVED
```

En una siguiente iteracion puede reemplazarse por:

```text
PostgresUserAuditAdapter
OutboxUserAuditAdapter
KafkaUserAuditAdapter
```

## Innovation Projects

El modulo **Innovation Projects** administra el ciclo de vida de proyectos de innovacion. No maneja autenticacion ni credenciales. Consume la identidad autenticada desde Spring Security y valida usuarios/campus mediante puertos.

Boundaries del modulo:

```text
Si hace login, genera JWT, refresh tokens o valida passwords -> Auth
Si administra datos institucionales del usuario -> User Management
Si administra ciclo de vida, equipo, evidencias, evaluacion o metricas de proyectos -> Innovation Projects
```

Responsabilidades:

- registro y edicion de proyectos
- eliminacion logica
- transiciones de estado
- busqueda avanzada y paginacion
- equipos, owners, mentores y revisores
- roadmap por etapas
- documentos y evidencias
- comentarios
- evaluaciones
- timeline de trazabilidad
- versionamiento del proyecto
- preparacion para KPIs, auditoria y eventos futuros

No responsabilidades:

- login
- OAuth2
- JWT
- refresh tokens
- passwords
- administracion general de usuarios
- asignacion de roles globales RBAC
- almacenamiento binario en PostgreSQL

Ubicacion:

```text
src/main/java/com/tecsup/edu/pe/innovationarea/modules/projects
```

Estructura:

```text
modules/projects
├── domain
│   ├── model
│   ├── valueobject
│   ├── exception
│   └── service
├── application
│   ├── port
│   │   ├── in
│   │   └── out
│   ├── usecase
│   ├── dto
│   └── mapper
├── infrastructure
│   ├── persistence
│   ├── storage
│   ├── team
│   ├── user
│   ├── campus
│   ├── audit
│   └── event
└── presentation
    └── rest
```

Clases principales:

```text
domain/model/Project.java
domain/model/ProjectMember.java
domain/model/ProjectStage.java
domain/model/ProjectDocument.java
domain/model/ProjectEvaluation.java
domain/model/ProjectComment.java
domain/model/ProjectKpi.java
domain/model/ProjectTimelineEvent.java
domain/model/InnovationLine.java

application/port/in/CreateProjectUseCase.java
application/port/in/SearchProjectsUseCase.java
application/port/in/AssignProjectMentorUseCase.java
application/port/in/UploadProjectDocumentUseCase.java
application/port/out/ProjectRepositoryPort.java
application/port/out/ProjectDocumentStoragePort.java
application/port/out/UserLookupPort.java
application/port/out/CampusLookupPort.java

infrastructure/persistence/adapter/ProjectPersistenceAdapter.java
infrastructure/storage/adapter/LocalProjectDocumentStorageAdapter.java
infrastructure/team/JdbcProjectTeamCandidateQueryAdapter.java
presentation/rest/controller/ProjectController.java
```

### Aggregate Project

`Project` es el aggregate root. Las reglas principales viven en dominio:

```text
create
updateDetails
changeStatus
markDeleted
addMember
removeMember
addStage
completeStage
addDocument
removeDocument
addComment
addEvaluation
addKpi
```

Campos principales:

```text
id
name
description
executiveSummary
innovationLineId
status
visibility
campusCode
careerCode
version
tags
deleted
createdBy
updatedBy
createdAt
updatedAt
members
stages
documents
evaluations
comments
timelineEvents
kpis
```

Estados soportados:

```text
DRAFT
SUBMITTED
IN_REVIEW
APPROVED
REJECTED
INCUBATION
COMPLETED
ARCHIVED
```

Roles dentro del proyecto:

```text
OWNER
MEMBER
MENTOR
REVIEWER
```

Transiciones de estado permitidas:

```text
DRAFT      -> SUBMITTED, ARCHIVED
SUBMITTED  -> IN_REVIEW, REJECTED, ARCHIVED
IN_REVIEW  -> APPROVED, REJECTED, ARCHIVED
APPROVED   -> INCUBATION, COMPLETED, ARCHIVED
REJECTED   -> DRAFT, ARCHIVED
INCUBATION -> COMPLETED, ARCHIVED
COMPLETED  -> ARCHIVED
ARCHIVED   -> estado final
```

Las transiciones se validan en:

```text
ProjectLifecyclePolicy
```

### Teams Candidatos Para Proyecto

Endpoint:

```text
GET /api/v1/projects/{projectId}/team-candidates
```

Permiso requerido:

```text
PROJECT_READ
```

Lista equipos activos disponibles para asociar a un proyecto. Excluye equipos que ya tienen una asociacion activa con ese proyecto. Es un read model del modulo Projects para soportar pantallas donde el usuario esta en el detalle del proyecto y necesita escoger grupos disponibles.

Query params:

```text
search     -> busca por nombre o descripcion del equipo
campusCode -> filtra por sede, por ejemplo LIMA
tag        -> filtra por tag textual del equipo
page       -> default 0
size       -> default 20, maximo 100
sort       -> updatedAt,desc | name,asc | campusCode,asc | createdAt,desc | memberCount,desc
```

Response:

```json
{
  "success": true,
  "data": {
    "content": [
      {
        "id": "uuid-team",
        "name": "Equipo Innovadores Lima",
        "description": "Equipo multidisciplinario",
        "campusCode": "LIMA",
        "status": "ACTIVE",
        "memberCount": 4,
        "tags": ["iot", "educacion"],
        "createdAt": "2026-05-30T15:00:00Z",
        "updatedAt": "2026-05-30T15:00:00Z"
      }
    ],
    "page": 0,
    "size": 20,
    "totalElements": 1,
    "totalPages": 1,
    "first": true,
    "last": true
  }
}
```

Arquitectura:

```text
ProjectTeamCandidateController
-> SearchProjectTeamCandidatesUseCase
-> ProjectTeamCandidateQueryPort
-> JdbcProjectTeamCandidateQueryAdapter
-> projects.projects + teams.teams + teams.team_projects + teams.team_members
```

Nota: este endpoint solo lista candidatos. La escritura de asociacion se mantiene en Teams mediante `POST /api/v1/teams/{teamId}/projects`, porque la relacion `TeamProject` pertenece actualmente al aggregate `Team`.

### Crear Proyecto

Endpoint:

```text
POST /api/v1/projects
```

Permiso requerido:

```text
PROJECT_CREATE
```

Request:

```json
{
  "name": "Sistema de monitoreo IoT",
  "description": "Proyecto de innovacion para monitoreo de variables industriales.",
  "executiveSummary": "MVP IoT para laboratorio institucional.",
  "innovationLineCode": "INDUSTRY_4_0",
  "visibility": "INTERNAL",
  "campusCode": "LIMA",
  "careerCode": "SOFTWARE",
  "startDate": "2026-06-01",
  "endDate": "2026-09-30",
  "tags": ["iot", "industria", "mvp"]
}
```

Response resumido:

```json
{
  "success": true,
  "data": {
    "id": "uuid",
    "name": "Sistema de monitoreo IoT",
    "status": "DRAFT",
    "visibility": "INTERNAL",
    "campusCode": "LIMA",
    "careerCode": "SOFTWARE",
    "startDate": "2026-06-01",
    "endDate": "2026-09-30",
    "version": 1,
    "createdBy": "uuid",
    "members": [
      {
        "userId": "uuid",
        "role": "OWNER",
        "active": true
      }
    ],
    "timeline": [
      {
        "type": "PROJECT_CREATED",
        "description": "Project created"
      }
    ]
  }
}
```

### Buscar Proyectos

Endpoint:

```text
GET /api/v1/projects
```

Permiso requerido:

```text
PROJECT_READ
```

Query params:

```text
search
status
innovationLineCode
campusCode
careerCode
ownerId
memberId
mentorId
tag
startFrom
endTo
availableOn
createdFrom
createdTo
page
size
sort
```

Ejemplo:

```bash
curl "http://localhost:8080/api/v1/projects?status=DRAFT&campusCode=LIMA&page=0&size=20" \
  -H "Authorization: Bearer <accessToken>"
```

Buscar proyectos disponibles en una fecha:

```bash
curl "http://localhost:8080/api/v1/projects?availableOn=2026-07-15&campusCode=LIMA&page=0&size=20" \
  -H "Authorization: Bearer <accessToken>"
```

Sort permitido:

```text
name
status
campusCode
careerCode
startDate
endDate
version
createdAt
updatedAt
```

Formato:

```text
sort=updatedAt,desc
sort=name,asc
```

La busqueda avanzada se implementa en:

```text
ProjectJpaSpecification
```

El controller solo traduce query params a `SearchProjectsQuery`.

### Equipos

Listar miembros:

```text
GET /api/v1/projects/{projectId}/members
```

Agregar miembro:

```text
POST /api/v1/projects/{projectId}/members
```

Permiso requerido:

```text
PROJECT_MEMBER_MANAGE
```

Request:

```json
{
  "userId": "uuid",
  "role": "MEMBER"
}
```

Remover miembro:

```text
DELETE /api/v1/projects/{projectId}/members/{userId}
```

El owner no puede removerse desde esta operacion. Esa regla vive en `ProjectMembershipPolicy`.

### Roadmap y Etapas

El proyecto puede tener una fecha general de ejecucion:

```text
startDate
endDate
```

Estas fechas representan la ventana institucional del proyecto. El roadmap se compone de etapas (`ProjectStage`) con sus propias fechas dentro de esa ventana.

Reglas de dominio:

```text
- startDate del proyecto no puede ser mayor que endDate.
- startDate de una etapa no puede ser menor que startDate del proyecto.
- endDate de una etapa no puede ser mayor que endDate del proyecto.
- al actualizar las fechas del proyecto, las etapas existentes deben seguir dentro del nuevo rango.
```

Estas reglas viven en el aggregate `Project` y en `ProjectStage`, no en el controller.

Listar etapas:

```text
GET /api/v1/projects/{projectId}/stages
```

Agregar etapa:

```text
POST /api/v1/projects/{projectId}/stages
```

Request:

```json
{
  "name": "Validacion de problema",
  "description": "Entrevistas con usuarios y validacion inicial.",
  "startDate": "2026-06-01",
  "endDate": "2026-06-15",
  "orderIndex": 1
}
```

Completar etapa:

```text
PATCH /api/v1/projects/{projectId}/stages/{stageId}/complete
```

### Mentor

Asignar mentor:

```text
PUT /api/v1/projects/{projectId}/mentor
```

Permiso requerido:

```text
PROJECT_MEMBER_MANAGE
```

Request:

```json
{
  "mentorId": "uuid"
}
```

Internamente el mentor se guarda como `ProjectMember` con rol `MENTOR`. Si el usuario ya era miembro activo del proyecto, el aggregate cambia su rol a `MENTOR` sin duplicar membresias.

Flujo:

```text
ProjectMentorController
-> AssignProjectMentorUseCase
-> UserLookupPort valida mentor activo
-> ProjectRepositoryPort carga aggregate
-> Project.assignMentor(...)
-> ProjectRepositoryPort guarda aggregate
-> ProjectAuditPort registra auditoria futura
-> ProjectEventPublisherPort publica evento futuro
```

### Documentos y Evidencias

El modulo soporta dos formas:

Registrar metadata de un documento ya alojado:

```text
POST /api/v1/projects/{projectId}/documents
```

Subir archivo al storage configurado:

```text
POST /api/v1/projects/{projectId}/documents/upload
Content-Type: multipart/form-data
```

Campos multipart:

```text
file
documentType
```

Limites configurados por defecto:

```text
MULTIPART_MAX_FILE_SIZE=20MB
MULTIPART_MAX_REQUEST_SIZE=25MB
```

Si el archivo excede el limite, la API responde `413 FILE_TOO_LARGE`.

Ejemplo:

```bash
curl -X POST "http://localhost:8080/api/v1/projects/{projectId}/documents/upload?documentType=EVIDENCE" \
  -H "Authorization: Bearer <accessToken>" \
  -F "file=@evidencia.pdf"
```

Configuracion de storage local para ambos modulos:

```text
DOCUMENT_STORAGE_PROVIDER=local
PROJECT_DOCUMENT_STORAGE_ROOT=/app/data/project-documents
PROJECT_DOCUMENT_PUBLIC_BASE_URL=/api/files/project-documents
```

En Docker Compose se monta un volumen persistente:

```text
project_documents_data:/app/data/project-documents
```

El archivo queda disponible bajo:

```text
/api/files/project-documents/{projectId}/{storedFileName}
```

### Storage S3 en Dev

En el perfil `dev`, cambie el selector compartido a `s3` para activar S3 en
proyectos y postulaciones:

```text
DOCUMENT_STORAGE_PROVIDER=s3
PROJECT_DOCUMENT_S3_BUCKET=innovation-area-dev
APPLICATION_DOCUMENT_S3_BUCKET=innovation-area-dev
PROJECT_DOCUMENT_S3_KEY_PREFIX=innovation-area-dev
AWS_REGION=us-east-1
AWS_ACCESS_KEY_ID=replace-me
AWS_SECRET_ACCESS_KEY=replace-me
AWS_SESSION_TOKEN=optional
```

Opcionalmente, si quieres que `fileUrl` sea una URL HTTP en vez de `s3://bucket/key`:

```text
AWS_S3_PUBLIC_BASE_URL=https://innovation-area-dev.s3.us-east-1.amazonaws.com
```

Los object keys se generan con esta estructura:

```text
{PROJECT_DOCUMENT_S3_KEY_PREFIX}/projects/{projectId}/documents/{uuid}-{fileName}
```

Ejemplo:

```text
innovation-area-dev/projects/d38eb879-5217-4ec5-bf6e-4be9bc0df432/documents/uuid-evidencia.pdf
```

Arquitectura:

```text
UploadProjectDocumentUseCase
-> ProjectDocumentStoragePort
-> S3ProjectDocumentStorageAdapter
-> shared ObjectStoragePort
-> S3ObjectStorageAdapter
-> AWS S3
```

Para otros modulos futuros, se reutiliza `shared.storage.ObjectStoragePort` con un adapter propio del modulo. Ejemplo: Users podria tener `UserAvatarStoragePort` que internamente delegue al mismo `ObjectStoragePort`.

El puerto especifico del modulo:

```text
ProjectDocumentStoragePort
```

mantiene las reglas de negocio de Projects separadas de la integracion tecnica con AWS.

Estrategia recomendada para produccion:

```text
S3 privado + object keys + pre-signed URLs
```

El modelo actual guarda metadata documental en PostgreSQL:

```text
fileName
fileUrl
contentType
size
documentType
uploadedBy
uploadedAt
```

No guarda binarios en base de datos.

Cuando se elimina un documento desde:

```text
DELETE /api/v1/projects/{projectId}/documents/{documentId}
```

el backend realiza tres acciones coordinadas:

```text
1. Elimina la fila de projects.project_documents mediante el agregado Project.
2. Borra el objeto fisico del storage configurado, local o S3, despues del commit de base de datos.
```

La IA ya no indexa documentos del modulo Projects. El conocimiento RAG vive sobre postulaciones en `applications.application_documents` e `intelligence.application_knowledge_chunks`. Si el borrado fisico del storage falla despues del commit, el backend registra un warning para futuro retry/outbox sin revertir la eliminacion ya confirmada en PostgreSQL.

### Evaluaciones

Endpoint:

```text
POST /api/v1/projects/{projectId}/evaluations
```

Permiso requerido:

```text
PROJECT_EVALUATE
```

Request:

```json
{
  "score": 85.50,
  "comments": "Proyecto viable para etapa de incubacion."
}
```

El score se valida entre:

```text
0.00 y 100.00
```

La regla vive en:

```text
ProjectEvaluationPolicy
```

### KPIs

Listar KPIs:

```text
GET /api/v1/projects/{projectId}/kpis
```

Registrar KPI:

```text
POST /api/v1/projects/{projectId}/kpis
```

Permiso requerido:

```text
PROJECT_KPI_MANAGE o PROJECT_UPDATE
```

Request:

```json
{
  "code": "PROTOTYPE_PROGRESS",
  "name": "Avance de prototipo",
  "value": "75%"
}
```

Los KPIs quedan asociados al proyecto y tambien generan evento de timeline `KPI_RECORDED`.

### Timeline

Endpoint:

```text
GET /api/v1/projects/{projectId}/timeline
```

Permisos requeridos:

```text
PROJECT_READ o PROJECT_TIMELINE_READ
```

Response:

```json
{
  "success": true,
  "data": [
    {
      "id": "uuid-event",
      "type": "STATUS_CHANGED",
      "description": "Project status changed from SUBMITTED to IN_REVIEW",
      "actorId": "uuid-user",
      "actor": {
        "id": "uuid-user",
        "fullName": "Grace Hopper",
        "institutionalEmail": "grace@tecsup.edu.pe",
        "userType": "TEACHER",
        "campusCode": "LIMA",
        "photoUrl": null
      },
      "occurredAt": "2026-05-30T15:00:00Z"
    }
  ]
}
```

El timeline se genera dentro del aggregate cuando ocurren eventos relevantes:

```text
PROJECT_CREATED
PROJECT_UPDATED
STATUS_CHANGED
MEMBER_ADDED
MEMBER_REMOVED
MENTOR_ASSIGNED
STAGE_ADDED
STAGE_COMPLETED
DOCUMENT_UPLOADED
DOCUMENT_REMOVED
COMMENT_ADDED
EVALUATED
KPI_RECORDED
DELETED
```

El timeline es generado por el aggregate `Project`, no por el controller. Esto permite trazabilidad consistente y prepara una futura estrategia de auditoria/outbox.

Arquitectura de lectura enriquecida:

```text
ProjectTimelineController
-> GetProjectTimelineUseCase
-> ProjectTimelineQueryPort
-> JdbcProjectTimelineQueryAdapter
-> projects.project_timeline_events + auth.users
```

### Lineas de Innovacion

Endpoint:

```text
GET /api/v1/projects/innovation-lines
```

Crear linea de innovacion:

```text
POST /api/v1/projects/innovation-lines
```

Permiso requerido:

```text
PROJECT_CATALOG_MANAGE
```

Request:

```json
{
  "code": "AI",
  "name": "Artificial Intelligence",
  "description": "Artificial intelligence innovation initiatives"
}
```

La API normaliza `code` a mayusculas, valida duplicados y crea la linea como activa.

Seed inicial:

```text
EDTECH
INDUSTRY_4_0
SUSTAINABILITY
ENTREPRENEURSHIP
SOCIAL_INNOVATION
```

Las lineas iniciales se crean automaticamente con:

```text
V11__seed_projects_catalog_permissions.sql
```

El permiso para administrar el catalogo de lineas de innovacion se crea con:

```text
V14__seed_project_catalog_manage_permission.sql
```

### Desacoplamiento

Projects no usa repositories de otros modulos desde controllers ni use cases. Para integraciones usa puertos:

```text
UserLookupPort
CampusLookupPort
ProjectDocumentStoragePort
ProjectAuditPort
ProjectEventPublisherPort
```

Hoy los adapters son internos del monolito. En una evolucion futura pueden ser REST clients, outbox, Kafka producers o storage cloud.

### Base de Datos

Schema:

```text
projects
```

Tablas principales:

```text
projects.projects
projects.innovation_lines
projects.project_members
projects.project_stages
projects.project_documents
projects.project_evaluations
projects.project_comments
projects.project_timeline_events
projects.project_kpis
```

Migraciones:

```text
V10__create_projects_schema_tables.sql
V11__seed_projects_catalog_permissions.sql
V14__seed_project_catalog_manage_permission.sql
V15__add_project_schedule_dates.sql
```

### Flujo Request-Response

Ejemplo al crear proyecto:

```text
POST /api/v1/projects
-> ProjectController
-> ProjectRestMapper
-> CreateProjectCommand
-> CreateProjectUseCase
-> UserLookupPort valida actor activo
-> CampusLookupPort valida campus
-> InnovationLineRepositoryPort valida linea
-> Project.create(...)
-> ProjectRepositoryPort.save(...)
-> ProjectAuditPort
-> ProjectEventPublisherPort
-> ProjectApplicationMapper
-> ProjectRestMapper
-> 201 Created
```

### Testing Sugerido

Prioridad de pruebas:

```text
domain:
- transiciones de estado
- owner no removible
- assign mentor
- rango de fechas del proyecto
- etapas dentro del rango del proyecto
- version increment
- timeline events

application:
- create project
- change status
- upload document con storage mock
- add evaluation
- add KPI

infrastructure:
- ProjectJpaSpecification
- ProjectPersistenceAdapter

presentation:
- permisos RBAC por endpoint
- validaciones Bean Validation
```

## Teams & Collaboration

El modulo **Teams & Collaboration** administra equipos, miembros, invitaciones y vinculacion de equipos con proyectos. No reemplaza a Projects: complementa la colaboracion grupal.

### Listado de miembros

Endpoint:

```text
GET /api/v1/teams/{teamId}/members
```

Permiso requerido:

```text
TEAM_READ
```

Devuelve los miembros del equipo con datos basicos del usuario asociado. El aggregate `TeamMember` conserva solo referencias por ID; el detalle del usuario se resuelve mediante un read model optimizado para el frontend.

Response:

```json
{
  "success": true,
  "data": [
    {
      "id": "uuid-team-member",
      "user": {
        "id": "uuid-user",
        "fullName": "Ada Lovelace",
        "institutionalEmail": "ada@tecsup.edu.pe",
        "userType": "STUDENT",
        "campusCode": "LIMA",
        "photoUrl": null
      },
      "role": "OWNER",
      "active": true,
      "joinedAt": "2026-05-30T15:00:00Z",
      "removedAt": null
    }
  ]
}
```

Arquitectura:

```text
TeamMemberController
-> ListTeamMembersUseCase
-> TeamMemberQueryPort
-> JdbcTeamMemberQueryAdapter
-> teams.team_members + auth.users
```

### Listado de invitaciones

Endpoint:

```text
GET /api/v1/teams/{teamId}/invitations
```

Permiso requerido:

```text
TEAM_READ
```

Devuelve las invitaciones del equipo con datos basicos del usuario invitado y del usuario que genero la invitacion. El dominio sigue guardando referencias por ID; el enriquecimiento se resuelve como read model para evitar multiples llamadas desde el frontend.

Response:

```json
{
  "success": true,
  "data": [
    {
      "id": "uuid-invitation",
      "invitedUserId": "uuid-user",
      "invitedBy": "uuid-owner",
      "invitedUser": {
        "id": "uuid-user",
        "fullName": "Ada Lovelace",
        "institutionalEmail": "ada@tecsup.edu.pe",
        "userType": "STUDENT",
        "campusCode": "LIMA",
        "photoUrl": null
      },
      "invitedByUser": {
        "id": "uuid-owner",
        "fullName": "Grace Hopper",
        "institutionalEmail": "grace@tecsup.edu.pe",
        "userType": "TEACHER",
        "campusCode": "LIMA",
        "photoUrl": null
      },
      "role": "MEMBER",
      "status": "PENDING",
      "message": "Los invito a participar en el equipo.",
      "expiresAt": "2026-06-06T15:00:00Z",
      "respondedAt": null,
      "createdAt": "2026-05-30T15:00:00Z"
    }
  ]
}
```

Arquitectura:

```text
TeamInvitationController
-> ListTeamInvitationsUseCase
-> TeamInvitationQueryPort
-> JdbcTeamInvitationQueryAdapter
-> teams.team_invitations + auth.users
```

### Actividad del equipo

Endpoint:

```text
GET /api/v1/teams/{teamId}/activity
```

Permisos requeridos:

```text
TEAM_READ o TEAM_ACTIVITY_READ
```

Devuelve el historial funcional del equipo con el actor enriquecido. El dominio mantiene `actorId`; la respuesta para frontend se resuelve mediante un read model SQL.

Response:

```json
{
  "success": true,
  "data": [
    {
      "id": "uuid-activity",
      "actor": {
        "id": "uuid-user",
        "fullName": "Grace Hopper",
        "institutionalEmail": "grace@tecsup.edu.pe",
        "userType": "TEACHER",
        "campusCode": "LIMA",
        "photoUrl": null
      },
      "type": "MEMBER_INVITED",
      "description": "Team member invited as MEMBER",
      "occurredAt": "2026-05-30T15:00:00Z"
    }
  ]
}
```

Arquitectura:

```text
TeamActivityController
-> ListTeamActivityUseCase
-> TeamActivityQueryPort
-> JdbcTeamActivityQueryAdapter
-> teams.team_participations + auth.users
```

### Candidatos para invitacion

Endpoint:

```text
GET /api/v1/teams/{teamId}/invitation-candidates
```

Permiso requerido:

```text
TEAM_INVITE
```

Sirve para poblar el selector del frontend cuando un owner o co-owner quiere invitar usuarios a un equipo.

Reglas:

```text
- Lista solo usuarios ACTIVE.
- Excluye usuarios que ya son miembros activos del equipo.
- Excluye usuarios que ya tienen una invitacion PENDING para ese equipo.
- Soporta paginacion, busqueda y filtros institucionales.
- No modifica datos; es un query use case del modulo teams.
```

Query params:

```text
search      -> busca por nombre completo o correo institucional
userType    -> STUDENT, TEACHER, ADMIN, STAFF, COORDINATOR
campusCode  -> sede institucional, por ejemplo LIMA
careerCode  -> carrera
areaCode    -> area
page        -> default 0
size        -> default 20, maximo 100
sort        -> fullName,asc | fullName,desc | email,asc | userType,asc | campusCode,asc
```

Response:

```json
{
  "success": true,
  "data": {
    "content": [
      {
        "id": "11111111-1111-1111-1111-111111111111",
        "fullName": "Ada Lovelace",
        "institutionalEmail": "ada@tecsup.edu.pe",
        "userType": "STUDENT",
        "campusCode": "LIMA",
        "careerCode": "SOFTWARE",
        "areaCode": null,
        "photoUrl": null
      }
    ],
    "page": 0,
    "size": 20,
    "totalElements": 1,
    "totalPages": 1,
    "first": true,
    "last": true
  }
}
```

Arquitectura:

```text
TeamInvitationController
-> SearchTeamInvitationCandidatesUseCase
-> TeamInvitationCandidateQueryPort
-> JdbcTeamInvitationCandidateQueryAdapter
-> auth.users + teams.team_members + teams.team_invitations
```

### Invitacion Masiva

Endpoint:

```text
POST /api/v1/teams/{teamId}/invitations/bulk
```

Permiso requerido:

```text
TEAM_INVITE
```

Request:

```json
{
  "members": [
    {
      "userId": "11111111-1111-1111-1111-111111111111",
      "role": "MEMBER"
    },
    {
      "userId": "22222222-2222-2222-2222-222222222222",
      "role": "OBSERVER"
    }
  ],
  "message": "Los invito a participar en el equipo.",
  "expiresInDays": 7
}
```

Reglas:

```text
- Si role viene vacio, se usa MEMBER.
- No agrega miembros directamente; crea invitaciones PENDING.
- El usuario se vuelve TeamMember solo cuando acepta la invitacion.
- Usuarios ya miembros activos se reportan como skipped.
- Usuarios con invitacion pendiente se reportan como skipped.
- Usuarios duplicados dentro del request se reportan como skipped.
- El maximo por request es 50 usuarios.
```

Response:

```json
{
  "success": true,
  "data": {
    "teamId": "uuid-team",
    "created": [
      {
        "userId": "11111111-1111-1111-1111-111111111111",
        "invitationId": "uuid-invitation",
        "role": "MEMBER",
        "status": "PENDING"
      }
    ],
    "skipped": [
      {
        "userId": "22222222-2222-2222-2222-222222222222",
        "reason": "INVITATION_ALREADY_PENDING"
      }
    ]
  }
}
```

Motivos posibles en `skipped`:

```text
USER_NOT_FOUND
USER_ALREADY_MEMBER
INVITATION_ALREADY_PENDING
DUPLICATED_IN_REQUEST
```

## Events Management

El modulo **Events Management** administra los eventos institucionales del area de innovacion: `Pitch Competition` e `Innovation Challenge`. Su responsabilidad es calendario, ediciones, convocatorias y retos; no maneja login, equipos, proyectos ni postulaciones finales.

Seed inicial:

```text
PITCH_COMPETITION
INNOVATION_CHALLENGE
```

### Eventos

Endpoint:

```text
GET  /api/v1/events
POST /api/v1/events
PUT  /api/v1/events/{eventId}
```

Permisos:

```text
EVENT_READ
EVENT_MANAGE
```

Request para crear evento:

```json
{
  "type": "PITCH_COMPETITION",
  "name": "Pitch Competition",
  "description": "Evento institucional para propuestas de innovacion"
}
```

Request para editar evento:

```json
{
  "name": "Pitch Competition 2026",
  "description": "Evento institucional actualizado para propuestas de innovacion",
  "active": true
}
```

La edicion del evento base solo permite actualizar `name`, `description` y `active`. El campo `type` no se edita porque define reglas de negocio: `PITCH_COMPETITION` usa convocatoria abierta y `INNOVATION_CHALLENGE` usa retos asociados a la edicion.

### Ediciones

Endpoint:

```text
GET  /api/v1/event-editions
GET  /api/v1/event-editions/public
GET  /api/v1/events/{eventId}/editions
POST /api/v1/events/{eventId}/editions
PUT  /api/v1/events/{eventId}/editions/{editionId}
PATCH /api/v1/events/{eventId}/editions/{editionId}/status
```

Una edicion representa una ejecucion concreta del evento, por ejemplo mitad de ano o fin de ano.

La edicion de datos generales solo se permite cuando la edicion esta en `DRAFT`. El endpoint `PUT /api/v1/events/{eventId}/editions/{editionId}` actualiza `name`, `year`, `period`, `startDate` y `endDate`; no cambia el estado. Para abrir, cerrar o archivar se usa `PATCH /status`.

Request para editar edicion:

```json
{
  "name": "Pitch Competition 2026 - Mitad de ano",
  "year": 2026,
  "period": "MID_YEAR",
  "startDate": "2026-06-01",
  "endDate": "2026-07-15"
}
```

`GET /api/v1/event-editions` es un read endpoint global para frontend administrativo. Devuelve ediciones paginadas con el evento padre incluido.

`GET /api/v1/event-editions/public` es el endpoint recomendado para participantes autenticados. Internamente fuerza ediciones `OPEN`, eventos activos y excluye ediciones vencidas; acepta `eventType`, `period`, `year`, `search`, `page`, `size` y `sort`, pero no expone filtros administrativos de estado.

Filtros:

```text
eventId      -> filtra por evento padre
eventType    -> PITCH_COMPETITION, INNOVATION_CHALLENGE
status       -> DRAFT, OPEN, CLOSED, ARCHIVED
period       -> MID_YEAR, END_YEAR
year         -> 2026
activeOnly   -> default true; si no se envia status, muestra solo OPEN y eventos activos
includePast  -> default false; excluye ediciones cuyo endDate ya paso
fromDate     -> rango desde; busca ediciones que se crucen con la fecha
toDate       -> rango hasta; busca ediciones que se crucen con la fecha
search       -> busca por nombre de edicion, nombre de evento o tipo de evento
page         -> default 0
size         -> default 20, maximo 100
sort         -> startDate,desc | startDate,asc | endDate,asc | year,desc | status,asc | eventName,asc | eventType,asc | createdAt,desc
```

Respuesta:

```json
{
  "success": true,
  "data": {
    "content": [
      {
        "id": "uuid-edition",
        "name": "Innovation Challenge 2026-I",
        "year": 2026,
        "period": "MID_YEAR",
        "startDate": "2026-06-01",
        "endDate": "2026-07-15",
        "status": "OPEN",
        "event": {
          "id": "uuid-event",
          "type": "INNOVATION_CHALLENGE",
          "name": "Innovation Challenge",
          "active": true
        }
      }
    ],
    "page": 0,
    "size": 20,
    "totalElements": 1,
    "totalPages": 1,
    "first": true,
    "last": true
  }
}
```

Request:

```json
{
  "name": "Pitch Competition 2026-I",
  "year": 2026,
  "period": "MID_YEAR",
  "startDate": "2026-06-01",
  "endDate": "2026-07-15",
  "status": "DRAFT"
}
```

Valores soportados:

```text
period: MID_YEAR, END_YEAR
status en creacion: DRAFT
```

Transiciones permitidas:

```text
DRAFT -> OPEN -> CLOSED -> ARCHIVED
```

### Convocatorias

Endpoint:

```text
GET  /api/v1/event-editions/{editionId}/calls
POST /api/v1/event-editions/{editionId}/calls
PATCH /api/v1/event-editions/{editionId}/calls/{callId}/status
```

Permisos:

```text
CALL_READ
CALL_MANAGE
```

Sirve para reemplazar el flujo informal de Google Forms con una convocatoria institucional modelada en backend.

Request:

```json
{
  "title": "Convocatoria abierta Pitch Competition 2026-I",
  "description": "Postulacion abierta para equipos estudiantiles",
  "startDate": "2026-06-01",
  "endDate": "2026-06-30",
  "status": "OPEN",
  "rules": "Enviar propuesta, integrantes y mentor.",
  "requirements": "Correo institucional activo.",
  "maxTeamSize": 5
}
```

Reglas de lifecycle:

```text
- Una convocatoria nueva debe iniciar en DRAFT.
- Transicion permitida: DRAFT -> OPEN -> CLOSED -> ARCHIVED.
- Una convocatoria solo puede abrirse si su edicion esta OPEN.
- Las fechas de la convocatoria deben estar dentro del rango de la edicion.
- Una convocatoria no puede abrirse si su endDate ya paso.
```

### Retos

Endpoint:

```text
GET  /api/v1/event-editions/{editionId}/challenges
POST /api/v1/event-editions/{editionId}/challenges
PATCH /api/v1/event-editions/{editionId}/challenges/{challengeId}/status
```

Permisos:

```text
CHALLENGE_READ
CHALLENGE_MANAGE
```

Se usa solo para ediciones cuyo evento padre sea `INNOVATION_CHALLENGE`, donde los participantes presentan ideas para resolver un reto especifico. Si se intenta crear o gestionar un reto sobre una edicion de `PITCH_COMPETITION`, el backend responde un error de negocio `EVENT_CHALLENGE_NOT_ALLOWED`.

Request:

```json
{
  "title": "Reto de eficiencia energetica",
  "description": "Soluciones para optimizar consumo energetico en campus",
  "problemStatement": "Reducir el consumo energetico sin afectar la operacion academica.",
  "expectedOutcome": "Prototipo funcional o propuesta validada.",
  "sponsor": "Area de Innovacion TECSUP",
  "innovationLineCode": "SUSTAINABILITY",
  "status": "OPEN"
}
```

Reglas de lifecycle:

```text
- Un reto nuevo debe iniciar en DRAFT.
- Transicion permitida: DRAFT -> OPEN -> CLOSED -> ARCHIVED.
- Un reto solo puede abrirse si su edicion esta OPEN.
- Un reto solo puede crearse o gestionarse en ediciones de INNOVATION_CHALLENGE.
```

### Enums en Swagger y Postman

Los request DTO documentan los valores permitidos con OpenAPI `allowableValues`. Al abrir Swagger o importar `/api/v3/api-docs/events-management` en Postman, los campos enum aparecen con el contrato esperado.

```text
event.type: PITCH_COMPETITION, INNOVATION_CHALLENGE
edition.period: MID_YEAR, END_YEAR
creation status: DRAFT
transition status: DRAFT, OPEN, CLOSED, ARCHIVED
```

Arquitectura:

```text
Event REST Controller
-> Event Use Case
-> Event Repository Port
-> JPA Persistence Adapter
-> events.* tables
```

Limite de alcance actual:

```text
- Events no crea proyectos automaticamente.
- Events no crea equipos automaticamente.
- Events no recibe ni revisa postulaciones directamente.
- Applications conecta convocatorias/retos con usuarios y deja preparada la conversion posterior a Projects/Teams.
```

## OAuth2 Google

Inicio del flujo:

```text
GET http://localhost:8080/api/oauth2/authorization/google
```

Flujo:

```text
1. El frontend abre /api/oauth2/authorization/google.
2. Spring Security redirige a Google.
3. Google retorna a /api/login/oauth2/code/google.
4. El backend valida que el email sea institucional.
5. El backend crea o reutiliza el usuario.
6. El backend genera un codigo temporal en Redis.
7. El backend redirige al frontend con ?code=...
8. El frontend llama POST /api/v1/auth/oauth2/exchange.
9. El backend devuelve accessToken y refreshToken.
```

Variables requeridas:

```bash
GOOGLE_CLIENT_ID=replace-me
GOOGLE_CLIENT_SECRET=replace-me
FRONTEND_OAUTH2_CALLBACK_URI=http://localhost:5173/auth/oauth2/callback
FRONTEND_OAUTH2_FAILURE_URI=http://localhost:5173/auth/login
```

Redirect URI que debe registrarse en Google Cloud Console:

```text
http://localhost:8080/api/login/oauth2/code/google
```

Dominios institucionales permitidos en dev:

```text
tecsup.edu.pe
tecsup.pe
gmail.com
```

Se puede configurar con:

```bash
AUTH_ALLOWED_EMAIL_DOMAINS=tecsup.edu.pe,tecsup.pe,gmail.com
```

## MFA Para Usuarios Locales

MFA se implementa dentro de **Auth & Access Management** y aplica al login tradicional email/password. Google OAuth2 conserva el MFA propio de la cuenta Google; el backend no duplica ese segundo factor para el login federado.

Arquitectura:

```text
MfaController
-> MFA Use Case
-> MFA Repository / Crypto / TOTP Ports
-> JPA Persistence Adapter + AES-GCM + HMAC TOTP Adapter
-> auth.user_mfa_settings / auth.mfa_challenges / auth.mfa_recovery_codes
```

Tablas:

```text
auth.user_mfa_settings     configuracion TOTP por usuario
auth.mfa_challenges        challenges temporales luego de password correcto
auth.mfa_recovery_codes    codigos de recuperacion hasheados
```

Variables:

```bash
AUTH_MFA_ENABLED=true
AUTH_MFA_REQUIRED_ROLES=ADMIN,INNOVATION_ADMIN
AUTH_MFA_CHALLENGE_TTL_MINUTES=5
AUTH_MFA_MAX_ATTEMPTS=5
AUTH_MFA_ISSUER="TECSUP Innovation"
AUTH_MFA_ENCRYPTION_KEY="change-me-with-a-long-secret"
```

Flujo de activacion:

```text
1. Usuario local inicia sesion normalmente y obtiene JWT.
2. Front llama GET /api/v1/auth/mfa/status para saber si MFA esta activo.
3. Front llama POST /api/v1/auth/mfa/setup.
4. Backend devuelve secret y otpauthUri para QR.
5. Usuario escanea en Google Authenticator, Microsoft Authenticator, 1Password, etc.
6. Front llama POST /api/v1/auth/mfa/setup/verify con codigo de 6 digitos.
7. Backend activa MFA y devuelve recovery codes. Esos codigos solo se muestran una vez.
```

Flujo de login con MFA activo:

```text
1. Front llama POST /api/v1/auth/login con email/password.
2. Si password es correcto y MFA esta activo, backend NO emite JWT todavia.
3. Backend responde mfaRequired=true, mfaChallengeId y mfaExpiresAt.
4. Front pide el codigo TOTP al usuario.
5. Front llama POST /api/v1/auth/mfa/challenge/verify con challengeId y code.
6. Backend verifica TOTP o recovery code y recien ahi emite accessToken + refreshToken.
```

Ejemplo de respuesta inicial cuando MFA esta activo:

```json
{
  "success": true,
  "data": {
    "accessToken": null,
    "refreshToken": null,
    "tokenType": null,
    "expiresIn": 0,
    "user": null,
    "mfaRequired": true,
    "mfaChallengeId": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
    "mfaExpiresAt": "2026-06-29T20:10:00Z"
  }
}
```

Buenas practicas aplicadas:

- El secreto TOTP no se guarda en claro; se cifra con AES-GCM.
- Los recovery codes no se guardan en claro; se almacenan hasheados con SHA-256.
- Los challenges tienen expiracion y limite de intentos.
- La verificacion MFA queda desacoplada de la emision JWT mediante `AuthTokenIssuer`.
- Controllers no acceden a repositories ni contienen reglas de negocio.

## Recuperacion / Activacion De Contrasena Y AWS SES

El flujo de recuperacion y activacion pertenece a **Auth & Access Management** porque cambia credenciales locales. No aplica a usuarios OAuth-only de Google.

Arquitectura:

```text
PasswordRecoveryController
-> RequestPasswordResetUseCase / RequestAccountActivationUseCase / ResetPasswordUseCase
-> PasswordResetTokenRepositoryPort + EmailSenderPort
-> JPA Persistence Adapter + SES/Log Email Adapter
-> auth.password_reset_tokens
```

Endpoints:

```http
POST /api/v1/auth/password/forgot
POST /api/v1/auth/password/reset
```

Flujo frontend para recuperacion:

```text
1. Usuario solicita recuperacion con su correo.
2. Front llama POST /api/v1/auth/password/forgot.
3. Backend siempre responde el mismo mensaje para evitar enumeracion de usuarios.
4. Si el usuario local existe y esta activo, backend genera token de un solo uso y envia correo.
5. Usuario abre el enlace del correo: FRONTEND_PASSWORD_RESET_URL?token=...
6. Front muestra formulario de nueva contrasena.
7. Front llama POST /api/v1/auth/password/reset con token y newPassword.
8. Backend valida token, cambia contrasena y revoca sesiones activas.
```

Flujo frontend para activacion de usuario local creado por un administrador:

```text
1. Admin crea usuario con POST /api/v1/users usando un correo cuyo dominio no esta en AUTH_ALLOWED_EMAIL_DOMAINS.
2. Backend crea el usuario como LOCAL/PENDING, sin password.
3. Backend registra una notificacion de activacion en users.user_import_activation_outbox.
4. El scheduler procesa la outbox, genera token de un solo uso y envia correo de activacion.
5. Usuario abre FRONTEND_PASSWORD_RESET_URL?token=...
6. Front muestra formulario para crear contrasena.
7. Front llama POST /api/v1/auth/password/reset con token y newPassword.
8. Backend valida token, guarda passwordHash y cambia el usuario a ACTIVE.
9. Usuario ya puede iniciar sesion con POST /api/v1/auth/login.
```

Si el usuario local pendiente perdio el correo, puede llamar `POST /api/v1/auth/password/forgot`; la respuesta sigue siendo generica y, si corresponde, se reenvia un enlace de activacion.

Respuesta generica de `forgot`:

```json
{
  "success": true,
  "data": {
    "message": "Si el correo existe, enviaremos instrucciones de recuperacion."
  }
}
```

Variables:

```bash
MAIL_PROVIDER=log
MAIL_FROM_EMAIL=no-reply@tecsup.edu.pe
MAIL_FROM_NAME="TECSUP Innovacion"
MAIL_REPLY_TO=innovation@tecsup.edu.pe
AWS_REGION=us-east-1
FRONTEND_PASSWORD_RESET_URL=http://localhost:5173/auth/password/reset
AUTH_PASSWORD_RESET_TOKEN_TTL_MINUTES=15
```

Providers:

```text
MAIL_PROVIDER=log  -> dev/test, escribe el correo en logs y no usa AWS.
MAIL_PROVIDER=ses  -> prod, envia correos usando Amazon SES SDK v2.
```

Configuracion AWS SES:

```text
1. Entrar a Amazon SES en la region configurada, por defecto us-east-1.
2. Verificar identidad de dominio, recomendado tecsup.edu.pe, o correo individual para pruebas.
3. Configurar DKIM en DNS con los registros que entrega SES.
4. Configurar SPF y DMARC del dominio institucional.
5. Si SES esta en Sandbox, verificar destinatarios de prueba o solicitar salida de Sandbox.
6. Asignar permisos IAM al backend para ses:SendEmail y ses:SendRawEmail.
7. En prod usar IAM Role si corre en AWS; en local usar AWS_ACCESS_KEY_ID y AWS_SECRET_ACCESS_KEY.
```

Politicas de seguridad:

```text
- Token raw solo viaja por correo.
- En base de datos solo se guarda token_hash.
- Token expira y es de un solo uso.
- Forgot no revela si el correo existe.
- Reset no cambia ni desactiva MFA.
- Reset revoca refresh tokens y sesiones Redis activas.
```

## Redis

Redis se usa para control de sesiones y codigos temporales OAuth2.

Keys principales:

```text
auth:session:{sessionId}
auth:oauth2:code:{code}
```

Esto permite:

- logout por sesion
- revocacion futura de sesiones
- validacion de sesion activa aunque el JWT no haya expirado
- exchange OAuth2 sin exponer tokens en query string

## Configuracion Local

Profile por defecto:

```text
dev
```

Configuracion principal:

```text
src/main/resources/application.yaml
src/main/resources/application-dev.yml
src/main/resources/application-prod.yml
src/test/resources/application-test.yml
```

Dev usa:

```text
PostgreSQL: jdbc:postgresql://127.0.0.1:5432/innovation_dev
Redis: 127.0.0.1:6379
Backend: http://localhost:8080/api
Frontend permitido por CORS: http://localhost:5173
Project documents: ./data/project-documents
```

## Levantar Entorno Local

Levantar PostgreSQL y Redis:

```bash
docker compose up -d postgres redis
```

Arrancar backend:

```bash
./mvnw spring-boot:run
```

Al arrancar, Flyway ejecuta las migraciones pendientes.

## Levantar Todo con Docker Compose

Construir el backend y levantar servicios:

```bash
docker compose up --build
```

Servicios:

```text
postgres: localhost:5432
redis: localhost:6379
backend: localhost:8080
```

## Application Intelligence

Modulo enterprise para asistencia IA sobre postulaciones de innovacion. Sigue la misma arquitectura hexagonal que los demas modulos:

```text
modules/intelligence
├── domain
├── application
│   ├── port/in
│   ├── port/out
│   └── usecase
├── infrastructure
│   ├── chat
│   ├── embedding
│   ├── persistence
│   ├── application
│   └── prompt
└── presentation
    └── rest
```

### Que Hace

- Crea sesiones de chat por usuario autenticado.
- Guarda memoria conversacional en PostgreSQL.
- Inyecta contexto base de la postulacion en sesiones application-scoped: titulo, problema, solucion, impacto esperado, evento/convocatoria/reto, sede, carrera, linea de innovacion, integrantes y documentos registrados.
- Reindexa conocimiento de postulaciones en pgvector.
- Usa Gemini Embedding 2 para generar embeddings.
- Divide PDFs registrados en postulaciones por paginas y vectoriza cada pagina como entrada multimodal, sin Apache Tika.
- Adjunta al `ChatClient` solo las paginas PDF recuperadas por similitud, no el PDF completo por defecto.
- Usa Spring AI `ChatClient` para responder en streaming.
- Devuelve fuentes usadas por cada respuesta.
- Protege endpoints con JWT y permisos RBAC.

### Endpoints

```http
POST /api/v1/intelligence/chat/sessions
GET  /api/v1/intelligence/chat/sessions
GET  /api/v1/intelligence/chat/sessions/{sessionId}/messages
POST /api/v1/intelligence/chat/sessions/{sessionId}/messages/stream

POST /api/v1/intelligence/applications/{applicationId}/chat/sessions
GET  /api/v1/intelligence/applications/{applicationId}/chat/sessions

POST /api/v1/intelligence/applications/{applicationId}/knowledge/reindex
GET  /api/v1/intelligence/applications/{applicationId}/knowledge/chunks
```

Flujo recomendado para frontend por postulacion:

```text
1. Entrar al detalle de una postulacion.
2. Verificar que la postulacion tenga conocimiento indexado:
   GET  /api/v1/intelligence/applications/{applicationId}/knowledge/chunks
3. Si no hay chunks activos, un usuario autorizado debe ejecutar:
   POST /api/v1/intelligence/applications/{applicationId}/knowledge/reindex
4. Crear o listar sesiones del usuario para esa postulacion:
   POST /api/v1/intelligence/applications/{applicationId}/chat/sessions
   GET  /api/v1/intelligence/applications/{applicationId}/chat/sessions
5. Enviar preguntas a la sesion:
   POST /api/v1/intelligence/chat/sessions/{sessionId}/messages/stream
6. El backend usa el applicationId guardado en intelligence.chat_sessions y consulta solo vectores de esa postulacion.
```

En sesiones contextualizadas por postulacion, el frontend ya no necesita mandar `applicationId` en cada mensaje. El `applicationId` del body se mantiene solo para el chat global y se rechaza si intenta contradecir el scope guardado en la sesion.
Si se intenta crear una sesion scoped o preguntar sobre una postulacion sin chunks activos, el backend responde `AI_APPLICATION_NOT_INDEXED`. Esto evita abrir chats que no tienen evidencia RAG disponible.

El endpoint streaming devuelve Server-Sent Events:

```text
event: token
event: sources
event: done
event: error
```

`event: sources` incluye trazabilidad para UI: `sourceName`, `sourceType`, `pageNumber`, `fileUrl`, `signedFileUrl`, `signedFileUrlExpiresAt`, `citationLabel`, `score` y `snippet`. Para PDFs, `fileUrl` es la referencia registrada y `signedFileUrl` es la URL temporal que el frontend debe abrir si existe.

### Permisos

```text
AI_APPLICATION_CHAT
AI_KNOWLEDGE_READ
AI_KNOWLEDGE_INDEX
```

Flyway los asigna a:

```text
ADMIN
INNOVATION_ADMIN
```

### Variables

```env
GOOGLE_GENAI_API_KEY=...
GOOGLE_GENAI_CHAT_MODEL=gemini-2.0-flash
GOOGLE_GENAI_EMBEDDING_MODEL=gemini-embedding-2
GOOGLE_GENAI_EMBEDDING_DIMENSIONS=1536
AI_CHAT_MEMORY_WINDOW=8
AI_MAX_CONTEXT_CHUNKS=8
AI_MAX_PDF_MEDIA_PER_QUESTION=3
AI_SIMILARITY_THRESHOLD=0.7
APPLICATION_DOCUMENT_S3_PRESIGNED_URL_TTL_MINUTES=10
```

Los prompts no estan hardcodeados en services. Se leen desde YAML:

```yaml
intelligence:
  chat:
    prompt:
      system-template: ...
      user-template: ...
```

### Flujo RAG

1. Un usuario con `AI_KNOWLEDGE_INDEX` ejecuta reindex sobre una postulacion.
2. El backend toma el expediente IA de la postulacion: perfil de postulacion, documento de propuesta, integrantes registrados y linea de innovacion.
3. Las fuentes textuales se dividen en chunks.
4. Los PDFs de la postulacion se leen desde storage local o S3, se dividen por paginas y cada pagina se vectoriza con Gemini Embedding 2 usando `application/pdf`.
5. Cada chunk textual y cada pagina PDF multimodal se guarda en pgvector.
6. Los chunks se guardan en `intelligence.application_knowledge_chunks` con metadata institucional: postulacion, fuente, usuario, fechas, sede y linea de innovacion.
7. El usuario crea una sesion de chat global o una sesion contextualizada a una postulacion.
8. Si la sesion tiene `application_id`, cada pregunta consulta pgvector filtrando estrictamente por esa postulacion.
9. El backend obtiene el contexto base de la postulacion, vectoriza la pregunta, consulta pgvector y arma el prompt con memoria reciente y fuentes recuperadas.
10. El backend envia al LLM los chunks recuperados por similitud y, si hay paginas PDF relevantes, adjunta solo esas paginas hasta `AI_MAX_PDF_MEDIA_PER_QUESTION`.
11. Spring AI transmite la respuesta token por token.
12. Al final se emiten las fuentes y se guarda la respuesta con trazabilidad en PostgreSQL.

Nota MVP: por ahora solo se vectorizan archivos PDF como contenido documental binario. DOCX/PPTX quedan fuera hasta agregar conversion a PDF o un adapter documental especifico. Cada PDF se divide en paginas de una sola pagina antes de generar embeddings y antes de adjuntar evidencia al chat.

## Probar Login con cURL

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@tecsup.edu.pe","password":"ChangeMe123!"}'
```

Probar usuario actual:

```bash
curl http://localhost:8080/api/v1/auth/me \
  -H "Authorization: Bearer <accessToken>"
```

## Tests

Ejecutar tests:

```bash
./mvnw test
```

El profile de test usa H2 para levantar el contexto de Spring sin depender de PostgreSQL local.

## Buenas Practicas Aplicadas

- Controllers delgados.
- Repositories no se usan desde controllers.
- Dominio sin Spring ni JPA.
- Casos de uso en application.
- Puertos de entrada y salida.
- Adapters tecnicos en infrastructure.
- DTOs separados por frontera.
- Refresh tokens opacos y hasheados.
- Access token JWT de corta duracion.
- Redis para sesion activa.
- Flyway para versionado de base de datos.
- Swagger deshabilitable en produccion.
- Profiles separados para dev, prod y test.
- Context path versionado bajo `/api`.

## Convenciones

- Controllers: `*Controller`
- Casos de uso inbound: `*UseCase`
- Implementaciones de casos de uso: `*Service`
- Puertos outbound: `*Port`
- Adapters: `*Adapter`
- JPA entities: `*JpaEntity`
- DTOs REST: `*Request`, `*Response`
- DTOs de application: `*Command`, `*Result`
- Mappers por frontera: REST, application, persistence

## Roadmap Sugerido

- Agregar endpoint administrativo para listar roles.
- Agregar asignacion de roles a usuarios.
- Agregar revocacion de sesiones desde panel admin.
- Agregar auditoria de login/logout.
- Agregar tests unitarios de casos de uso.
- Agregar Testcontainers para PostgreSQL y Redis.
- Agregar CI/CD con ejecucion de tests y build Docker.

### Portadas de proyectos

El registro `POST /v1/projects` conserva el contrato JSON y admite también
`multipart/form-data` con `project` (JSON) y `cover` (JPEG, hasta 2 MiB y
16 megapíxeles). La edición con portada usa `PUT /v1/projects/{id}/cover`
con las mismas partes y conserva el permiso de edición del proyecto.
La edición JSON habitual conserva la portada existente. Una imagen inválida
devuelve el código `INVALID_PROJECT_COVER`.

`GET /v1/projects/{id}/cover` devuelve el JPEG si el usuario tiene permiso
de lectura y acceso al proyecto. Si no hay portada devuelve 404.
Las portadas se guardan en el volumen local configurado por
`MENTOR_DASHBOARD_COVER_ROOT` y se reutilizan en las vistas de mentoría.
El montaje del backend debe permitir escritura. No se necesita migración.

#### Búsqueda por texto de eventos

Los listados de ediciones, convocatorias y retos combinan `search` con los
filtros existentes. Se verificó en PostgreSQL local que un término sin
coincidencias devuelve una página vacía con HTTP 200 y que un término presente
devuelve los registros correspondientes. El contrato y los permisos son los mismos.

#### Portadas y plazos de postulación

La creación y edición de ediciones y convocatorias conserva el JSON habitual.
Opcionalmente, las mismas rutas aceptan `multipart/form-data` con `data`
(JSON) y `cover` (JPEG de hasta 2 MiB y 16 megapíxeles). La imagen y los datos
se guardan en la misma transacción. Un JPEG inválido devuelve HTTP 400 con
`INVALID_EVENT_COVER`. La edición sin archivo conserva la portada.

`GET /v1/event-editions/{id}/cover` y `GET /v1/event-calls/{id}/cover`
requieren autenticación. Los usuarios con permiso de gestión del recurso
pueden ver portadas sin publicar. Para otros usuarios solo se muestran
portadas de recursos abiertos de eventos activos. Si no hay portada visible
se devuelve HTTP 404. Flyway V52 crea las tablas de portadas.

La respuesta de requisitos de postulación incluye `callStartDate` y
`callEndDate` cuando corresponde a una convocatoria. El detalle del
participante usa ese plazo para Pitch Competition y mantiene el de la
edición para Innovation Challenge.

Se verificó la migración en PostgreSQL local, ambos contratos multipart en
OpenAPI y el rechazo de JPEG ilegible en las dos rutas de alta.

#### Avisos operativos por perfil

La migración V53 agrega cinco tipos configurables en
`GET /api/v1/notifications/preferences`. Las entregas respetan las
preferencias y se disparan tras confirmar la transacción de origen.

| Tipo | Cuándo se genera | Destino |
|---|---|---|
| `APPLICATION_SUBMITTED` | Envío inicial o reenvío de una postulación | Administradores activos con `APPLICATION_REVIEW`, salvo quien realizó el envío |
| `MENTOR_ASSIGNMENT_RESPONDED` | Aceptación o rechazo de la invitación de mentoría | Usuario que asignó al docente |
| `TEAM_INVITATION_RESPONDED` | Aceptación o rechazo de una invitación de equipo | Usuario que invitó |
| `SESSION_CANCELLED` | Cancelación de una sesión programada | Participantes del proyecto o equipo vinculados |
| `SESSION_COMPLETED` | Finalización de una sesión programada | Participantes del proyecto o equipo vinculados |

Las resoluciones de postulaciones referidas usan la preferencia existente
`REFERRAL_STATUS` para el docente referente. El postulante sigue recibiendo
`APPLICATION_STATUS`. Los avisos históricos conservan su tipo y estado.

### Roles institucionales y acceso al catálogo

Flyway V54 traslada las cuentas de `SUPER_ADMIN` a `ADMIN` y las de
`INNOVATION_COORDINATOR` a `INNOVATION_ADMIN`. Después retira los códigos
anteriores. `ADMIN` conserva la administración de usuarios y de la matriz.
`INNOVATION_ADMIN` opera proyectos, equipos, eventos y postulaciones sin
permisos `USER_*` ni `ROLE_*`. La autenticación consulta las autoridades
vigentes de la cuenta incluso si el JWT se emitió antes del cambio.

`GUEST` es el rol inicial de acceso al catálogo para cuentas nuevas de Google.
`APPLICANT` se puede asignar desde Gestión de usuarios y habilita crear, enviar,
editar y consultar las postulaciones propias. Las cuentas Invitado con
postulaciones previas reciben también Postulante durante la migración.
El catálogo se consulta en `GET /v1/event-editions/public`; Invitado y Postulante
tienen el permiso `EVENT_CATALOG_READ`.

`GET /v1/projects/{projectId}/mentor/candidates?search=...` permite buscar hasta
25 docentes activos por nombre o correo con `PROJECT_MEMBER_MANAGE` y rol
`ADMIN` o `INNOVATION_ADMIN`. Responde 403 si falta autorización y 404 si el
proyecto no existe.

Verificación local de V54 en PostgreSQL. Las cuentas administrativas existentes
conservaron el acceso. Las pruebas con cuentas temporales comprobaron catálogo,
postulaciones propias, listados internos, directorio, matriz y búsqueda de
asesores según el rol. La navegación se comprobó con Playwright en escritorio y móvil.

### Invitaciones de equipo por correo

`POST /v1/teams/{teamId}/invitations/bulk` acepta el campo opcional `sendEmail`.
Con `true`, cada invitación recién creada genera, tras confirmar la transacción, un aviso al correo institucional registrado del invitado mediante el proveedor de correo configurado. La invitación se puede responder desde Notificaciones. El lote conserva sus permisos, su respuesta `created` / `skipped` y las validaciones de membresía e invitaciones pendientes. El envío de correo no se intenta para registros omitidos.

### Formatos de documentos de proyecto

La política de documentos valida extensión y MIME y admite PDF, PNG, JPEG, WebP, DOCX, XLSX, CSV, TXT, PPTX y ZIP. El máximo de la política es 25 MB y sigue aplicándose el límite multipart del entorno. La misma política se usa en mensajes, actas y adjuntos de hitos.

### Diarios de progreso

`GET/PUT /v1/projects/{projectId}/progress-boards` carga o guarda los tableros de un proyecto. Requiere acceso de colaboración activo y permiso `PROJECT_READ`. El cliente envía `revision` y `boards`. Una edición concurrente devuelve 409 y permite recargar la revisión compartida. `GET /v1/projects/{projectId}/progress-boards/activity?taskId=…` devuelve las últimas 100 revisiones que afectaron a esa tarea, con autor autenticado y fecha del servidor. La migración V57 crea las tablas sin modificar los proyectos existentes.

`GET /v1/projects/{projectId}/progress-boards/attachments/{documentId}` verifica pertenencia al proyecto y devuelve un documento registrado allí. La carga usa el endpoint de documentos del proyecto y conserva sus permisos de gestión.
