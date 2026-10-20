-- El docente puede proponer y seguir únicamente sus propios referidos.
-- La revisión institucional de cualquier postulación corresponde a los evaluadores.
DELETE FROM auth.role_permissions rp
USING auth.roles r, auth.permissions p
WHERE rp.role_id = r.id
  AND rp.permission_id = p.id
  AND r.code = 'TEACHER'
  AND p.code = 'APPLICATION_REVIEW';
