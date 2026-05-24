# Innovation Area Backend

Backend enterprise para el sistema institucional del area de innovacion de TECSUP.

Los modulos implementados actualmente son:

- **Auth & Access Management**
- **User Management**

Ambos siguen Spring Boot 3.5, Java 21, PostgreSQL, Redis, Flyway, arquitectura hexagonal, Clean Architecture y monolito modular enterprise.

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
└── users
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

Esta capa no debe depender de Spring, JPA, Redis, JWT ni HTTP.

### Application

Ubicacion:

```text
modules/auth/application
modules/users/application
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

Implementa los puertos definidos por application.

### Presentation

Ubicacion:

```text
modules/auth/presentation
modules/users/presentation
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
│       ├── domain
│       ├── application
│       ├── infrastructure
│       └── presentation
│   └── users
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
```

Acceso directo al grupo User Management:

```text
http://localhost:8080/api/swagger-ui/index.html?urls.primaryName=user-management
```

OpenAPI JSON del grupo:

```text
http://localhost:8080/api/v3/api-docs/user-management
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
