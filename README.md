# Plataforma CDI de Tecsup · Backend

API REST para el Sistema de Gestión de Proyectos de Innovación de Tecsup. Gestiona el ciclo desde la convocatoria y la postulación hasta la formalización del proyecto, el seguimiento de hitos y la evaluación de entregables.

[Capturas](#capturas) · [Inicio rápido](#inicio-rápido) · [Arquitectura](#arquitectura) · [Referencia técnica](docs/referencia-backend.md) · [Repositorio del frontend](https://github.com/pierdlcr2006/frontend-innovation-area)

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

## Arquitectura

El backend es un monolito modular con arquitectura hexagonal. Cada módulo mantiene su dominio, casos de uso, infraestructura y adaptadores REST.

| Área | Responsabilidad |
| --- | --- |
| Acceso y usuarios | Autenticación, cuentas, roles y permisos. |
| Eventos y postulaciones | Convocatorias, propuestas, revisión y formalización de proyectos. |
| Proyectos y equipos | Hitos, documentos, mentoría, entregables y evaluaciones. |
| Reportes y notificaciones | Indicadores, exportación y avisos del flujo. |
| Inteligencia de postulaciones | Asistencia de IA y búsqueda semántica con Gemini y pgvector. |

## Documentación técnica

- [Referencia del backend](docs/referencia-backend.md) · Arquitectura, contratos REST, seguridad y configuración.
- [Flujo de conversión](docs/application-project-conversion.md) · De la postulación aceptada al proyecto.
- [Mentoría docente](docs/teacher-p1-contract.md) · Acceso y asignaciones.
- [Entregables, sesiones y actas](docs/teacher-p2-contract.md) · Operaciones y permisos del flujo docente.

Para ejecutar las pruebas de Maven:

```bash
./mvnw test
```
