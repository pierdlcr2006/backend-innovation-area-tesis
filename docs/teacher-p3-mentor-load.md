# Informe de carga y actividad del docente (P3)

`GET /v1/reports/MENTOR_LOAD?from=AAAA-MM-DD&to=AAAA-MM-DD` requiere rol `TEACHER` y permiso `REPORT_READ_OWN`. La identidad se toma del token; no existe parámetro `mentorId` para consultar a otro docente. Devuelve `mentorId`, fechas efectivas y cuatro contadores explícitos: `assignedProjects`, `sessions`, `feedback`, `evaluations`.

Los límites de fecha son inclusivos en UTC. Proyectos asignados cuenta proyectos distintos con alta de membresía `MENTOR` en el período; sesiones cuenta sesiones no canceladas por fecha de inicio; feedback cuenta comentarios `MENTOR_FEEDBACK` no eliminados por fecha de creación; evaluaciones suma las rúbricas de entregables y evaluaciones históricas de proyecto realizadas por el docente. Se excluyen proyectos eliminados. Sin fechas se consulta el historial completo.

`GET /v1/reports/MENTOR_LOAD/export?format=PDF|XLSX` descarga las cuatro métricas y las gráficas de sesiones por semana, horas de asesoría realizada por proyecto, avance de hitos y próximas entregas. `POST /v1/reports/schedules` acepta `type=MENTOR_LOAD` para un docente con `REPORT_READ_OWN`; el proceso programado ejecuta el informe con el `createdBy` de la programación, nunca con una identidad enviada por el cliente. El correo contiene un resumen y la ruta de descarga autenticada, no un adjunto. La programación conserva intervalo mínimo de una hora, zona horaria IANA y los endpoints existentes para listar/desactivar programaciones propias.

Los tipos institucionales siguen requiriendo `REPORT_SCHEDULE` y un docente no puede programarlos. `MENTOR_LOAD` no aparece en el dashboard institucional ni en la consulta genérica de reportes, donde faltaría el contexto de identidad.

En PDF, las gráficas aparecen después del resumen. En XLSX, cada gráfica tiene una hoja con su imagen y los datos de origen en celdas editables. Sesiones y horas siguen el rango inclusivo en UTC y excluyen sesiones canceladas. Horas suma solo la duración registrada de las sesiones cerradas. Hitos y las próximas cinco entregas reflejan el estado actual de los proyectos asesorados. El endpoint y los permisos se mantienen y no hay migración.
