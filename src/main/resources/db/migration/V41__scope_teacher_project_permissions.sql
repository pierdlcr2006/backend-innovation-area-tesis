-- El docente consulta y acompaña proyectos asignados; no administra ni evalúa todos los proyectos.
INSERT INTO auth.permissions (id, code, module, description, active) VALUES
('20000000-0000-0000-0000-000000000142', 'PROJECT_STAGE_COMPLETE', 'PROJECTS', 'Completar hitos del proyecto como mentor activo', TRUE),
('20000000-0000-0000-0000-000000000143', 'REPORT_READ_OWN', 'REPORTS', 'Consultar solo reportes propios de mentoría', TRUE)
ON CONFLICT (code) DO UPDATE SET
    module = EXCLUDED.module,
    description = EXCLUDED.description,
    active = EXCLUDED.active;

DELETE FROM auth.role_permissions rp
USING auth.roles r, auth.permissions p
WHERE rp.role_id = r.id
  AND rp.permission_id = p.id
  AND r.code = 'TEACHER'
  AND p.code IN ('PROJECT_CREATE', 'PROJECT_UPDATE', 'PROJECT_DOCUMENT_MANAGE', 'PROJECT_EVALUATE');

INSERT INTO auth.role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM auth.roles r
JOIN auth.permissions p ON p.code IN ('PROJECT_STAGE_COMPLETE', 'REPORT_READ_OWN')
WHERE r.code = 'TEACHER'
ON CONFLICT (role_id, permission_id) DO NOTHING;
