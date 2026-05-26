INSERT INTO auth.permissions (id, code, module, description, active) VALUES
('20000000-0000-0000-0000-000000000032', 'PROJECT_CATALOG_MANAGE', 'PROJECTS', 'Manage project catalogs such as innovation lines', TRUE)
ON CONFLICT (code) DO UPDATE SET
    module = EXCLUDED.module,
    description = EXCLUDED.description,
    active = EXCLUDED.active;

INSERT INTO auth.role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM auth.roles r
JOIN auth.permissions p ON p.code = 'PROJECT_CATALOG_MANAGE'
WHERE r.code IN ('SUPER_ADMIN', 'ADMIN', 'INNOVATION_ADMIN')
ON CONFLICT (role_id, permission_id) DO NOTHING;
