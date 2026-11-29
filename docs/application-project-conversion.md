# Conversión de postulaciones en proyectos

Una postulación en estado `ACCEPTED` se puede formalizar desde su detalle administrativo. El formulario recupera los datos de la propuesta para que el administrador confirme la información del proyecto.

- `POST /v1/applications/{applicationId}/project` recibe el formulario de creación de proyecto y devuelve `{ projectId }` en el sobre habitual. Requiere `APPLICATION_CONVERT_TO_PROJECT` y `PROJECT_CREATE`. Si la postulación ya tiene proyecto, devuelve el mismo identificador.
- `GET /v1/applications/{applicationId}/project` devuelve el vínculo persistente. Requiere `APPLICATION_REVIEW` y `PROJECT_READ`. Ambos endpoints excluyen el rol docente.
- Una postulación sin vínculo que aún no está aceptada devuelve `APPLICATION_CONVERSION_REQUIRES_ACCEPTANCE`. La ausencia de la postulación o de su vínculo en la consulta devuelve 404.
- Flyway V51 registra la postulación, el proyecto, el responsable y la fecha de conversión. La clave primaria por postulación, la restricción única de proyecto y el bloqueo de fila protegen contra duplicados. La creación, la inscripción de integrantes y el cambio a `CONVERTED_TO_PROJECT` se confirman en una transacción.
- El proyecto comienza como borrador. El postulante se incorpora como propietario y los demás integrantes como miembros. El administrador conserva el rol de propietario que otorga el flujo existente de registro. La propuesta y sus adjuntos siguen accesibles en la postulación original. Se notifica al postulante y al docente referente, si corresponde.

El detalle de la postulación permite abrir el proyecto después de la conversión. La ficha del proyecto da acceso a Asignaciones, desde donde se puede gestionar el equipo, invitar a un asesor o consultar la hoja de ruta y los documentos.

Verificación realizada con las pruebas de servicio y OpenAPI, una prueba de solicitudes concurrentes en una copia temporal de PostgreSQL con V51 aplicada y pruebas Playwright en escritorio y móvil. La prueba de concurrencia confirmó un único proyecto, ambos integrantes registrados y la postulación en estado convertido.

Para repetir la prueba de concurrencia, usar una base desechable llamada `cdi_conversion_verify_51` con el esquema vigente y V51 aplicada. La prueba requiere una postulación de referencia y tres usuarios activos. Ejecutar `./mvnw -Dtest=ApplicationConversionPostgresTest test` con `CDI_CONVERSION_TEST_HOST`, `CDI_CONVERSION_TEST_USER` y `CDI_CONVERSION_TEST_PASSWORD` configurados para esa base. La prueba deja registros en la base desechable.
