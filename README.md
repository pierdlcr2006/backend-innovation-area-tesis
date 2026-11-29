# Plataforma CDI de Tecsup · Backend

API REST para el Sistema de Gestión de Proyectos de Innovación de Tecsup. Gestiona el ciclo desde la convocatoria y la postulación hasta la formalización del proyecto, el seguimiento de hitos y la evaluación de entregables.

[Capturas](#capturas) · [Inicio rápido](#inicio-rápido) · [Flujo de datos](#flujo-de-datos) · [Arquitectura](#arquitectura) · [Referencia técnica](docs/referencia-backend.md) · [Repositorio del frontend](https://github.com/pierdlcr2006/frontend-innovation-area)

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
- [Configuración y ejecución con Maven](docs/referencia-backend.md#levantar-entorno-local)

El servicio usa Java 21 y Spring Boot. PostgreSQL y Redis respaldan la operación, y Flyway aplica las migraciones del esquema al iniciar.

### Configuración de desarrollo

El perfil `dev` sirve la API bajo `/api`. El frontend local usa Vite en el puerto 5173 y se conecta al backend en el puerto 8080.

| Componente | Configuración |
| --- | --- |
| PostgreSQL | Conserva cuentas, proyectos, postulaciones y evaluaciones. Flyway aplica las migraciones al iniciar. |
| Redis | Docker Compose lo conecta al backend mediante la red interna. |
| Archivos adjuntos | `DOCUMENT_STORAGE_PROVIDER` selecciona almacenamiento local o S3. |
| IA asistiva | `GOOGLE_GENAI_API_KEY` habilita la integración con Gemini. PostgreSQL con pgvector permite la búsqueda semántica. |

Las opciones completas y los perfiles de ejecución se describen en la [referencia de configuración](docs/referencia-backend.md#configuracion-local).

## Flujo de datos

1. **Convocatoria y postulación.** La API registra la propuesta, sus participantes y los documentos requeridos.
2. **Revisión y formalización.** Una postulación aceptada puede convertirse en un proyecto que conserva el vínculo con su expediente de origen.
3. **Seguimiento.** El proyecto reúne hitos, entregables, asesorías y actas. El docente registra las evaluaciones y su retroalimentación.
4. **Consulta.** Según sus permisos, los usuarios consultan sus proyectos, reciben avisos y acceden a los reportes.

## Arquitectura

El backend es un monolito modular con arquitectura hexagonal. Cada módulo mantiene su dominio, casos de uso, infraestructura y adaptadores REST.

| Área | Responsabilidad |
| --- | --- |
| Acceso y usuarios | Autenticación, cuentas, roles y permisos. |
| Eventos y postulaciones | Convocatorias, propuestas, revisión y formalización de proyectos. |
| Proyectos y equipos | Hitos, documentos, mentoría, entregables y evaluaciones. |
| Reportes y notificaciones | Indicadores, exportación y avisos del flujo. |
| Inteligencia de postulaciones | Asistencia de IA y búsqueda semántica con Gemini y pgvector. |

## Explorar los contratos de la API

Abre Swagger UI con el perfil `dev` y elige el grupo del área que quieras revisar. La especificación [OpenAPI en JSON](http://localhost:8080/api/v3/api-docs) también está disponible en el servidor local. Las operaciones protegidas requieren un token válido y los permisos del perfil correspondiente.

## Documentación técnica

- [Referencia del backend](docs/referencia-backend.md) · Arquitectura, contratos REST, seguridad y configuración.
- [Flujo de conversión](docs/application-project-conversion.md) · De la postulación aceptada al proyecto.
- [Mentoría docente](docs/teacher-p1-contract.md) · Acceso y asignaciones.
- [Entregables, sesiones y actas](docs/teacher-p2-contract.md) · Operaciones y permisos del flujo docente.

## Pruebas

Ejecuta la suite de Maven desde la raíz del backend:

```bash
./mvnw test
```

La [referencia de pruebas](docs/referencia-backend.md#tests) describe la configuración de test y las áreas cubiertas.
