# Contrato docente P3

Todas las rutas indicadas usan el prefijo global `/api` y autenticación JWT.

## Recordatorios de sesiones (6.4)

- Un proceso revisa cada cinco minutos las sesiones `SCHEDULED` con inicio en las próximas 24 horas y mentoría aún activa. Envía `SESSION_REMINDER` al mentor y a los integrantes activos del proyecto/equipo vinculado, con `referenceType=MENTOR_SESSION` y `referenceId=sessionId`.
- Un bloqueo transaccional y la comprobación de avisos previos impiden repetir el recordatorio para el mismo destinatario, sesión y hora de inicio. Si la sesión se reprograma a otra hora, puede enviarse un recordatorio nuevo. Una sesión cancelada o finalizada no genera avisos.
- La frecuencia se ajusta con `mentoring.sessions.reminder.poll-ms` (predeterminado `300000`); el proceso puede desactivarse con `mentoring.sessions.reminder.enabled=false`. Cuando una sesión se agenda con menos de 24 horas de anticipación, el recordatorio se envía en la próxima revisión.
