INSERT INTO auth.permissions (id, code, module, description, active) VALUES
('20000000-0000-0000-0000-000000000140', 'REPORT_READ', 'REPORTS', 'Consultar y exportar reportes institucionales', TRUE),
('20000000-0000-0000-0000-000000000141', 'REPORT_SCHEDULE', 'REPORTS', 'Programar reportes institucionales', TRUE)
ON CONFLICT (code) DO UPDATE SET
    module = EXCLUDED.module,
    description = EXCLUDED.description,
    active = EXCLUDED.active;

INSERT INTO auth.role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM auth.roles r
JOIN auth.permissions p ON p.module = 'REPORTS'
WHERE r.code IN ('SUPER_ADMIN', 'ADMIN', 'INNOVATION_ADMIN', 'INNOVATION_COORDINATOR')
ON CONFLICT (role_id, permission_id) DO NOTHING;
