# Innovation Area Backend

Backend enterprise para el sistema institucional del area de innovacion de TECSUP.

Los modulos implementados actualmente son:

- **Auth & Access Management**
- **User Management**
- **Innovation Projects**
- **Teams & Collaboration**

Todos siguen Spring Boot 3.5, Java 21, PostgreSQL, Redis, Flyway, arquitectura hexagonal, Clean Architecture y monolito modular enterprise.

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
└── teams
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
- `TeamMember`
- `TeamInvitation`
- `TeamProject`
- `TeamParticipation`
- roles internos como `OWNER`, `CO_OWNER`, `MEMBER`, `MENTOR`, `REVIEWER`, `OBSERVER`
- reglas de ownership, invitaciones, participacion y vinculacion con proyectos

Esta capa no debe depender de Spring, JPA, Redis, JWT ni HTTP.

### Application

Ubicacion:

```text
modules/auth/application
modules/users/application
modules/projects/application
modules/teams/application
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

En `teams`, responsable de orquestar casos de uso:

- `CreateTeamService`
- `UpdateTeamService`
- `DeleteTeamService`
- `SearchTeamsService`
- `InviteTeamMemberService`
- `AcceptTeamInvitationService`
- `RejectTeamInvitationService`
- `CancelTeamInvitationService`
- `RemoveTeamMemberService`
- `LeaveTeamService`
- `ChangeTeamMemberRoleService`
- `LinkTeamProjectService`
- `UnlinkTeamProjectService`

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
- persistence adapters de equipos
- adapters de lookup de usuarios, proyectos y campus para Teams
- notification adapter preparado para invitaciones

Implementa los puertos definidos por application.

### Presentation

Ubicacion:

```text
modules/auth/presentation
modules/users/presentation
modules/projects/presentation
modules/teams/presentation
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
│   └── teams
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
GET    /api/v1/projects/innovation-lines
```

Endpoints Teams & Collaboration:

```text
GET    /api/v1/teams
POST   /api/v1/teams
GET    /api/v1/teams/{teamId}
PUT    /api/v1/teams/{teamId}
DELETE /api/v1/teams/{teamId}

GET    /api/v1/teams/{teamId}/members
DELETE /api/v1/teams/{teamId}/members/{userId}
PATCH  /api/v1/teams/{teamId}/members/{userId}/role
POST   /api/v1/teams/{teamId}/leave

GET    /api/v1/teams/{teamId}/invitations
POST   /api/v1/teams/{teamId}/invitations
POST   /api/v1/teams/invitations/{invitationId}/accept
POST   /api/v1/teams/invitations/{invitationId}/reject
POST   /api/v1/teams/{teamId}/invitations/{invitationId}/cancel

GET    /api/v1/teams/{teamId}/projects
POST   /api/v1/teams/{teamId}/projects
DELETE /api/v1/teams/{teamId}/projects/{projectId}

GET    /api/v1/teams/{teamId}/activity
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
```

Acceso directo al grupo User Management:

```text
http://localhost:8080/api/swagger-ui/index.html?urls.primaryName=user-management
```

Acceso directo al grupo Innovation Projects:

```text
http://localhost:8080/api/swagger-ui/index.html?urls.primaryName=innovation-projects
```

Acceso directo al grupo Teams & Collaboration:

```text
http://localhost:8080/api/swagger-ui/index.html?urls.primaryName=teams-collaboration
```

OpenAPI JSON del grupo:

```text
http://localhost:8080/api/v3/api-docs/user-management
```

OpenAPI JSON del grupo Innovation Projects:

```text
http://localhost:8080/api/v3/api-docs/innovation-projects
```

OpenAPI JSON del grupo Teams & Collaboration:

```text
http://localhost:8080/api/v3/api-docs/teams-collaboration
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
role: SUPER_ADMIN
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

Roles iniciales:

```text
SUPER_ADMIN
ADMIN
INNOVATION_ADMIN
INNOVATION_COORDINATOR
TEACHER
STUDENT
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
```

Permisos usados por Teams & Collaboration:

```text
TEAM_READ
TEAM_CREATE
TEAM_UPDATE
TEAM_DELETE
TEAM_MEMBER_MANAGE
TEAM_INVITE
TEAM_INVITATION_RESPOND
TEAM_ROLE_ASSIGN
TEAM_PROJECT_LINK
TEAM_ACTIVITY_READ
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
      "roles": ["SUPER_ADMIN"],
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
│   └── campus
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

Los roles se asignan mediante puertos:

```text
RoleLookupPort
UserRoleRepositoryPort
```

Los controllers de User Management no usan repositories directamente.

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
  "phone": "+51 999 999 999",
  "photoUrl": "https://example.com/photo.png",
  "campusCode": "LIMA",
  "careerCode": "SOFTWARE",
  "areaCode": "INNOVATION",
  "userType": "STUDENT",
  "status": "ACTIVE",
  "provider": "GOOGLE"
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

Sort permitido:

```text
name
status
campusCode
careerCode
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

Subir archivo al storage local configurado:

```text
POST /api/v1/projects/{projectId}/documents/upload
Content-Type: multipart/form-data
```

Campos multipart:

```text
file
documentType
```

Ejemplo:

```bash
curl -X POST "http://localhost:8080/api/v1/projects/{projectId}/documents/upload?documentType=EVIDENCE" \
  -H "Authorization: Bearer <accessToken>" \
  -F "file=@evidencia.pdf"
```

Configuracion de storage:

```text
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

Para produccion, el puerto:

```text
ProjectDocumentStoragePort
```

puede reemplazarse por un adapter S3, MinIO o GCS sin tocar dominio ni casos de uso.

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

### Lineas de Innovacion

Endpoint:

```text
GET /api/v1/projects/innovation-lines
```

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

El modulo **Teams & Collaboration** administra equipos institucionales, miembros, invitaciones, ownership interno, participacion y vinculacion entre equipos y proyectos. No maneja autenticacion, JWT, OAuth2, passwords ni sesiones tecnicas.

Boundaries del modulo:

```text
Si hace login, genera tokens o controla sesiones -> Auth
Si administra datos institucionales del usuario -> User Management
Si administra ciclo de vida del proyecto -> Innovation Projects
Si administra colaboracion, equipos e invitaciones -> Teams & Collaboration
```

Responsabilidades:

- creacion y edicion de equipos
- eliminacion logica
- busqueda y paginacion
- invitaciones a usuarios activos
- aceptacion, rechazo y cancelacion de invitaciones
- miembros activos e historicos
- roles internos del equipo
- ownership management
- salida voluntaria del equipo
- vinculacion con proyectos existentes
- actividad colaborativa para trazabilidad futura
- preparacion multi-campus, auditoria y eventos futuros

Ubicacion:

```text
src/main/java/com/tecsup/edu/pe/innovationarea/modules/teams
```

Estructura:

```text
modules/teams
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
│   ├── user
│   ├── project
│   ├── campus
│   ├── notification
│   ├── audit
│   └── event
└── presentation
    └── rest
```

Clases principales:

```text
domain/model/Team.java
domain/model/TeamMember.java
domain/model/TeamInvitation.java
domain/model/TeamProject.java
domain/model/TeamParticipation.java

application/port/in/CreateTeamUseCase.java
application/port/in/SearchTeamsUseCase.java
application/port/in/InviteTeamMemberUseCase.java
application/port/in/AcceptTeamInvitationUseCase.java
application/port/in/ChangeTeamMemberRoleUseCase.java
application/port/in/LinkTeamProjectUseCase.java
application/port/out/TeamRepositoryPort.java
application/port/out/UserLookupPort.java
application/port/out/ProjectLookupPort.java
application/port/out/CampusLookupPort.java

infrastructure/persistence/adapter/TeamPersistenceAdapter.java
presentation/rest/controller/TeamController.java
presentation/rest/controller/TeamInvitationController.java
presentation/rest/controller/TeamMemberController.java
presentation/rest/controller/TeamProjectController.java
```

### Aggregate Team

`Team` es el aggregate root. Las reglas principales viven en dominio:

```text
create
updateDetails
markDeleted
inviteMember
acceptInvitation
rejectInvitation
cancelInvitation
removeMember
leave
changeMemberRole
linkProject
unlinkProject
```

Campos principales:

```text
id
name
description
campusCode
tags
status
deleted
version
createdBy
updatedBy
createdAt
updatedAt
members
invitations
projects
participations
```

Estados del equipo:

```text
ACTIVE
INACTIVE
ARCHIVED
```

Roles internos:

```text
OWNER
CO_OWNER
MEMBER
MENTOR
REVIEWER
OBSERVER
```

Estados de invitacion:

```text
PENDING
ACCEPTED
REJECTED
EXPIRED
CANCELLED
```

### Crear Equipo

Endpoint:

```text
POST /api/v1/teams
```

Permiso requerido:

```text
TEAM_CREATE
```

Request:

```json
{
  "name": "Equipo IoT Lima",
  "description": "Equipo multidisciplinario para iniciativas IoT.",
  "campusCode": "LIMA",
  "tags": ["iot", "mvp", "software"]
}
```

Al crear el equipo, el usuario autenticado queda como `OWNER` y se registra una actividad `TEAM_CREATED`.

### Buscar Equipos

Endpoint:

```text
GET /api/v1/teams
```

Permiso requerido:

```text
TEAM_READ
```

Query params:

```text
search
campusCode
status
memberId
projectId
tag
page
size
sort
```

Sort permitido:

```text
name
campusCode
status
version
createdAt
updatedAt
```

Ejemplo:

```bash
curl "http://localhost:8080/api/v1/teams?campusCode=LIMA&page=0&size=20&sort=updatedAt,desc" \
  -H "Authorization: Bearer <accessToken>"
```

La busqueda se implementa en:

```text
TeamJpaSpecification
```

### Invitaciones

Invitar usuario:

```text
POST /api/v1/teams/{teamId}/invitations
```

Permiso requerido:

```text
TEAM_INVITE
```

Request:

```json
{
  "invitedUserId": "uuid",
  "role": "MEMBER",
  "message": "Bienvenido al equipo.",
  "expiresInDays": 7
}
```

Aceptar invitacion:

```text
POST /api/v1/teams/invitations/{invitationId}/accept
```

Rechazar invitacion:

```text
POST /api/v1/teams/invitations/{invitationId}/reject
```

Permiso requerido:

```text
TEAM_INVITATION_RESPOND
```

Regla importante: solo el usuario invitado puede aceptar o rechazar su invitacion.

Cancelar invitacion:

```text
POST /api/v1/teams/{teamId}/invitations/{invitationId}/cancel
```

### Miembros y Ownership

Listar miembros:

```text
GET /api/v1/teams/{teamId}/members
```

Remover miembro:

```text
DELETE /api/v1/teams/{teamId}/members/{userId}
```

Cambiar rol interno:

```text
PATCH /api/v1/teams/{teamId}/members/{userId}/role
```

Request:

```json
{
  "role": "CO_OWNER"
}
```

Salir del equipo:

```text
POST /api/v1/teams/{teamId}/leave
```

Reglas de ownership:

```text
- no se puede remover al ultimo OWNER activo
- el ultimo OWNER no puede salir del equipo
- el ultimo OWNER no puede cambiarse a otro rol
```

Estas reglas viven en:

```text
TeamOwnershipPolicy
```

### Vincular Proyectos

Vincular proyecto existente:

```text
POST /api/v1/teams/{teamId}/projects
```

Permiso requerido:

```text
TEAM_PROJECT_LINK
```

Request:

```json
{
  "projectId": "uuid"
}
```

Desvincular proyecto:

```text
DELETE /api/v1/teams/{teamId}/projects/{projectId}
```

La existencia del proyecto se valida mediante:

```text
ProjectLookupPort
```

La implementacion actual usa consulta interna al schema `projects`. En una futura separacion a microservicios puede cambiarse por REST/gRPC sin tocar dominio ni casos de uso.

### Actividad

Endpoint:

```text
GET /api/v1/teams/{teamId}/activity
```

Eventos registrados:

```text
TEAM_CREATED
TEAM_UPDATED
MEMBER_INVITED
INVITATION_ACCEPTED
INVITATION_REJECTED
INVITATION_CANCELLED
MEMBER_REMOVED
MEMBER_LEFT
ROLE_CHANGED
PROJECT_LINKED
PROJECT_UNLINKED
TEAM_ARCHIVED
```

Esta actividad es parte del aggregate y prepara auditoria institucional futura.

### Base de Datos

Schema:

```text
teams
```

Tablas principales:

```text
teams.teams
teams.team_members
teams.team_invitations
teams.team_projects
teams.team_participations
```

Migraciones:

```text
V12__create_teams_schema_tables.sql
V13__seed_teams_permissions.sql
```

### Desacoplamiento

Teams usa puertos para integrarse con otros modulos:

```text
UserLookupPort
ProjectLookupPort
CampusLookupPort
TeamInvitationNotificationPort
TeamAuditPort
TeamEventPublisherPort
```

Hoy los adapters son internos del monolito. En una evolucion futura pueden reemplazarse por clientes externos, outbox, Kafka o servicios institucionales sin romper el dominio.

### Flujo Request-Response

Ejemplo al invitar miembro:

```text
POST /api/v1/teams/{teamId}/invitations
-> TeamInvitationController
-> TeamRestMapper
-> InviteTeamMemberCommand
-> InviteTeamMemberUseCase
-> UserLookupPort valida actor e invitado activos
-> TeamRepositoryPort carga aggregate
-> TeamInvitationPolicy valida duplicados y membresia
-> Team.inviteMember(...)
-> TeamRepositoryPort guarda aggregate
-> TeamInvitationNotificationPort
-> TeamEventPublisherPort
-> TeamApplicationMapper
-> TeamRestMapper
-> 200 OK
```

### Testing Sugerido

Prioridad de pruebas:

```text
domain:
- no remover ultimo OWNER
- aceptar invitacion pendiente
- evitar invitacion duplicada
- version increment
- vinculacion/desvinculacion de proyecto

application:
- create team
- invite member
- accept/reject invitation
- change member role
- link project

infrastructure:
- TeamJpaSpecification
- TeamPersistenceAdapter

presentation:
- permisos RBAC por endpoint
- validaciones Bean Validation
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
