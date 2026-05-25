# Innovation Area Backend

Backend enterprise para el sistema institucional del area de innovacion de TECSUP.

El primer modulo implementado es **Auth & Access Management**, construido con Spring Boot 3.5, Java 21, Spring Security, OAuth2 Google, JWT, PostgreSQL, Redis, Flyway y arquitectura hexagonal.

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

Modulo actual:

```text
src/main/java/com/tecsup/edu/pe/innovationarea/modules/auth
├── domain
├── application
├── infrastructure
└── presentation
```

### Domain

Ubicacion:

```text
modules/auth/domain
```

Responsable de reglas de negocio puras:

- `User`
- `Role`
- `Permission`
- `RefreshToken`
- `UserSession`
- value objects como `Email`, `UserId`, `RoleCode`, `PermissionCode`
- excepciones de dominio
- politicas como email institucional

Esta capa no debe depender de Spring, JPA, Redis, JWT ni HTTP.

### Application

Ubicacion:

```text
modules/auth/application
```

Responsable de orquestar casos de uso:

- `LoginService`
- `RefreshTokenService`
- `LogoutService`
- `GetCurrentUserService`
- `GoogleOAuth2LoginService`
- `OAuth2ExchangeService`
- `RbacAuthorizationService`
- `ListPermissionsService`
- `ListRolesService`
- `GetRoleService`
- `UpdateRolePermissionsService`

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
- access audit adapter preparado para auditoria futura

Implementa los puertos definidos por application.

### Presentation

Ubicacion:

```text
modules/auth/presentation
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
│   └── auth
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
GET  /api/v1/access/roles
GET  /api/v1/access/roles/{roleCode}
PUT  /api/v1/access/roles/{roleCode}/permissions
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

Grupo disponible:

```text
auth-access-management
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

Permisos administrativos principales:

```text
ROLE_READ
ROLE_ASSIGN
```

`ROLE_READ` permite consultar permisos y roles. `ROLE_ASSIGN` permite modificar asignaciones de roles a usuarios y actualizar permisos asignados a un rol.

## Access Role Management

El modulo Auth expone APIs para que un superadmin o usuario con permisos administrativos pueda consultar roles y gobernar permisos RBAC.

Listar permisos activos:

```text
GET /api/v1/access/permissions
```

Permiso requerido:

```text
ROLE_READ
```

Listar roles activos:

```text
GET /api/v1/access/roles
```

Permiso requerido:

```text
ROLE_READ
```

Ver detalle de un rol con sus permisos:

```text
GET /api/v1/access/roles/{roleCode}
```

Ejemplo:

```text
GET /api/v1/access/roles/STUDENT
```

Actualizar permisos asignados a un rol:

```text
PUT /api/v1/access/roles/{roleCode}/permissions
```

Permiso requerido:

```text
ROLE_ASSIGN
```

Request:

```json
{
  "permissions": [
    "USER_READ",
    "PROJECT_READ",
    "TEAM_INVITE"
  ]
}
```

Respuesta resumida:

```json
{
  "success": true,
  "data": {
    "code": "STUDENT",
    "name": "Student",
    "active": true,
    "permissions": [
      {
        "code": "PROJECT_READ",
        "module": "PROJECTS",
        "description": "Read innovation projects"
      }
    ]
  }
}
```

Reglas aplicadas:

```text
- solo se asignan permisos existentes y activos
- no se permite dejar un rol sin permisos
- SUPER_ADMIN no puede modificarse desde esta API
- los cambios quedan encapsulados en Auth & Access Management
```

Para el frontend, el flujo recomendado es:

```text
GET /api/v1/access/roles
GET /api/v1/access/roles/{roleCode}
GET /api/v1/access/permissions
PUT /api/v1/access/roles/{roleCode}/permissions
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

- Agregar asignacion de roles a usuarios.
- Agregar revocacion de sesiones desde panel admin.
- Agregar auditoria de login/logout.
- Persistir auditoria de cambios RBAC con `AccessAuditPort`.
- Agregar tests unitarios de casos de uso.
- Agregar Testcontainers para PostgreSQL y Redis.
- Agregar CI/CD con ejecucion de tests y build Docker.
