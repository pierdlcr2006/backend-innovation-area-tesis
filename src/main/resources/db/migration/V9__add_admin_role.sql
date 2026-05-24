INSERT INTO auth.roles (id, code, name, description, active)
VALUES ('10000000-0000-0000-0000-000000000007', 'ADMIN', 'Administrator', 'General administrative user management role', TRUE)
ON CONFLICT (code) DO NOTHING;

INSERT INTO auth.role_permissions (role_id, permission_id)
SELECT '10000000-0000-0000-0000-000000000007'::uuid, p.id
FROM auth.permissions p
WHERE p.code IN (
    'USER_READ',
    'USER_CREATE',
    'USER_UPDATE',
    'USER_DISABLE',
    'ROLE_READ',
    'ROLE_ASSIGN',
    'AUTH_SESSION_READ',
    'AUTH_SESSION_REVOKE'
)
ON CONFLICT (role_id, permission_id) DO NOTHING;
