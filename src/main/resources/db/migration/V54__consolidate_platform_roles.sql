-- Transfer memberships and grants before deleting the legacy roles.
INSERT INTO auth.user_roles (user_id, role_id)
SELECT ur.user_id, replacement.id
FROM auth.user_roles ur
JOIN auth.roles legacy ON legacy.id = ur.role_id
JOIN auth.roles replacement ON replacement.code = CASE legacy.code
    WHEN 'SUPER_ADMIN' THEN 'ADMIN'
    WHEN 'INNOVATION_COORDINATOR' THEN 'INNOVATION_ADMIN'
END
ON CONFLICT DO NOTHING;

INSERT INTO auth.role_permissions (role_id, permission_id)
SELECT replacement.id, rp.permission_id
FROM auth.role_permissions rp
JOIN auth.roles legacy ON legacy.id = rp.role_id
JOIN auth.roles replacement ON replacement.code = CASE legacy.code
    WHEN 'SUPER_ADMIN' THEN 'ADMIN'
    WHEN 'INNOVATION_COORDINATOR' THEN 'INNOVATION_ADMIN'
END
ON CONFLICT DO NOTHING;

DELETE FROM auth.user_roles
WHERE role_id IN (SELECT id FROM auth.roles WHERE code IN ('SUPER_ADMIN', 'INNOVATION_COORDINATOR'));
DELETE FROM auth.role_permissions
WHERE role_id IN (SELECT id FROM auth.roles WHERE code IN ('SUPER_ADMIN', 'INNOVATION_COORDINATOR'));
DELETE FROM auth.roles WHERE code IN ('SUPER_ADMIN', 'INNOVATION_COORDINATOR');

UPDATE auth.roles SET active = TRUE WHERE code IN ('ADMIN', 'INNOVATION_ADMIN');

INSERT INTO auth.user_roles (user_id, role_id)
SELECT ur.user_id, applicant.id
FROM auth.user_roles ur
JOIN auth.roles guest ON guest.id = ur.role_id AND guest.code = 'GUEST'
JOIN auth.roles applicant ON applicant.code = 'APPLICANT'
WHERE EXISTS (
    SELECT 1 FROM applications.project_applications a WHERE a.applicant_user_id = ur.user_id
)
ON CONFLICT DO NOTHING;

DELETE FROM auth.role_permissions rp
USING auth.roles r, auth.permissions p
WHERE rp.role_id = r.id AND rp.permission_id = p.id
  AND (
    (r.code = 'INNOVATION_ADMIN' AND (left(p.code, 5) IN ('USER_', 'ROLE_')))
    OR (r.code = 'GUEST')
  );

INSERT INTO auth.permissions (id, code, module, description, active)
VALUES ('20000000-0000-0000-0000-000000000154', 'EVENT_CATALOG_READ', 'EVENTS', 'Consultar el catálogo público de convocatorias', TRUE);

INSERT INTO auth.role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM auth.roles r
JOIN auth.permissions p ON p.code = 'EVENT_CATALOG_READ'
WHERE r.code IN ('GUEST', 'APPLICANT')
ON CONFLICT DO NOTHING;

UPDATE auth.roles SET name = 'Administrador de innovación', description = 'Gestiona el área de innovación y sus operaciones.'
WHERE code = 'INNOVATION_ADMIN';
UPDATE auth.roles SET name = 'Invitado', description = 'Consulta convocatorias y retos disponibles.'
WHERE code = 'GUEST';
UPDATE auth.roles SET name = 'Postulante', description = 'Consulta convocatorias y gestiona sus propias postulaciones.'
WHERE code = 'APPLICANT';

ALTER TABLE auth.roles ADD CONSTRAINT roles_code_not_retired
CHECK (code NOT IN ('SUPER_ADMIN', 'INNOVATION_COORDINATOR'));
