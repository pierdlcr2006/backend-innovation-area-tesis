# Inicio de Estudiante

El inicio consume el catálogo público, las postulaciones propias, el listado de
proyectos y el centro de notificaciones. El material mostrado depende del estado
real de cada cuenta. El detalle de proyecto carga sus etapas, participantes,
entregables y próximas sesiones desde los contratos existentes.

`GET /v1/projects` impone el identificador autenticado al filtro de integrante
para Estudiante. La búsqueda incluye membresías directas vigentes y proyectos de
equipos activos donde tiene membresía vigente. El mismo alcance se aplica al
detalle y a la portada. El detalle incluye el nombre de los integrantes vigentes. Docente conserva el alcance de mentoría activa y la
administración conserva sus filtros.

`GET /v1/applications/{id}/project` permite a Estudiante con permisos de
postulación propia y lectura de proyecto resolver una conversión propia. Devuelve
404 si la postulación no le pertenece o carece de conversión. El acceso al detalle
del proyecto se evalúa por separado.

El recorrido local de Estudiante muestra la observación, la aceptación y la
formalización de la misma propuesta antes de abrir el proyecto.

## Acciones desde el detalle

El estudiante puede enviar y reenviar entregables de proyectos a los que
pertenece. El responsable del proyecto con permiso de documentos puede cargar
un archivo nuevo. Otros participantes pueden seleccionar un archivo existente.
La descarga de la revisión actual del entregable exige `PROJECT_READ` y acceso
al proyecto. El análisis asistido continúa reservado al mentor activo.

Los responsables con `PROJECT_UPDATE` pueden completar hitos con confirmación.
La ficha permite enviar al chat del proyecto una solicitud de asesoría que
incluye horario propuesto en Lima y motivo. La sesión se registra en el
calendario cuando el asesor la agenda mediante el flujo vigente.

## Requisitos y portadas opcionales

Una edición abierta de Pitch Competition puede existir antes de abrir sus postulaciones.
La consulta de requisitos con `originType=OPEN_CALL` y sin convocatoria explícita
devuelve 200 con `eligible: false`, `callId: null` y el motivo visible. La validación
para crear o enviar postulaciones sigue exigiendo una convocatoria abierta.

La consulta autenticada de portada del proyecto devuelve 200 con JPEG si existe
y 204 si falta. Se mantienen el permiso y la comprobación de acceso al proyecto.
El frontend muestra su imagen de respaldo al recibir una respuesta sin imagen.
