# Consulta docente de equipos vinculados (P2, 8.1)

Las rutas llevan el prefijo global `/api`, requieren JWT y mantienen el sobre de respuesta `{ "success": true, "data": ... }`. No se añadió una API paralela: se amplió el acceso de lectura a las rutas de equipos existentes.

- `GET /api/v1/teams?projectId={projectId}` lista, con paginación y filtros existentes, los equipos vinculados de forma activa a ese proyecto. Para un docente sin privilegios de coordinación, `projectId` debe pertenecer a una mentoría activa suya. También puede buscar los equipos de los que sea integrante activo mediante `memberId` igual a su propio identificador; una búsqueda docente sin ninguno de esos filtros, o por otro integrante/proyecto, devuelve `403`.
- `GET /api/v1/teams/{teamId}` devuelve el detalle, integrantes y proyectos vinculados si el docente es integrante activo del equipo o mentor activo de al menos uno de sus proyectos vinculados. Conserva la privacidad de invitaciones: solo un propietario o copropietario ve las invitaciones de otros usuarios.
- `GET /api/v1/teams/{teamId}/members` y `GET /api/v1/teams/{teamId}/projects` siguen la misma regla de visibilidad del detalle.
- `GET /api/v1/teams/{teamId}/activity`, `/timeline` y `/members/{userId}/history` admiten al mentor activo del proyecto vinculado, además de integrantes históricos y administradores. Las rutas de historial conservan su paginación y filtros. Cuando la mentoría deja de estar activa o se desvincula el proyecto, el acceso por mentoría termina; un integrante histórico conserva el acceso que ya tenía.

Los administradores y coordinadores mantienen sus permisos anteriores. La comprobación se hace contra la membresía `MENTOR` activa del proyecto, no contra una invitación pendiente, y el docente no obtiene permisos de modificación del equipo por esta ampliación de lectura.
