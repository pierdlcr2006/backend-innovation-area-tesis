INSERT INTO auth.permissions (id, code, module, description, active) VALUES
('20000000-0000-0000-0000-000000000050', 'TEAM_READ', 'TEAMS', 'Read collaboration teams', TRUE),
('20000000-0000-0000-0000-000000000051', 'TEAM_CREATE', 'TEAMS', 'Create collaboration teams', TRUE),
('20000000-0000-0000-0000-000000000052', 'TEAM_UPDATE', 'TEAMS', 'Update collaboration teams', TRUE),
('20000000-0000-0000-0000-000000000053', 'TEAM_DELETE', 'TEAMS', 'Logically delete collaboration teams', TRUE),
('20000000-0000-0000-0000-000000000054', 'TEAM_MEMBER_MANAGE', 'TEAMS', 'Manage team members', TRUE),
('20000000-0000-0000-0000-000000000055', 'TEAM_INVITE', 'TEAMS', 'Invite users to teams and cancel invitations', TRUE),
('20000000-0000-0000-0000-000000000056', 'TEAM_INVITATION_RESPOND', 'TEAMS', 'Accept or reject team invitations', TRUE),
('20000000-0000-0000-0000-000000000057', 'TEAM_ROLE_ASSIGN', 'TEAMS', 'Assign internal team roles', TRUE),
('20000000-0000-0000-0000-000000000058', 'TEAM_PROJECT_LINK', 'TEAMS', 'Link teams with innovation projects', TRUE),
('20000000-0000-0000-0000-000000000059', 'TEAM_ACTIVITY_READ', 'TEAMS', 'Read team activity timeline', TRUE)
ON CONFLICT (code) DO UPDATE SET
    module = EXCLUDED.module,
    description = EXCLUDED.description,
    active = EXCLUDED.active;

INSERT INTO auth.role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM auth.roles r
JOIN auth.permissions p ON p.module = 'TEAMS'
WHERE r.code IN ('SUPER_ADMIN', 'ADMIN', 'INNOVATION_ADMIN')
ON CONFLICT (role_id, permission_id) DO NOTHING;

INSERT INTO auth.role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM auth.roles r
JOIN auth.permissions p ON p.code IN (
    'TEAM_READ',
    'TEAM_CREATE',
    'TEAM_UPDATE',
    'TEAM_MEMBER_MANAGE',
    'TEAM_INVITE',
    'TEAM_INVITATION_RESPOND',
    'TEAM_ROLE_ASSIGN',
    'TEAM_PROJECT_LINK',
    'TEAM_ACTIVITY_READ'
)
WHERE r.code = 'INNOVATION_COORDINATOR'
ON CONFLICT (role_id, permission_id) DO NOTHING;

INSERT INTO auth.role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM auth.roles r
JOIN auth.permissions p ON p.code IN (
    'TEAM_READ',
    'TEAM_CREATE',
    'TEAM_UPDATE',
    'TEAM_MEMBER_MANAGE',
    'TEAM_INVITE',
    'TEAM_INVITATION_RESPOND',
    'TEAM_PROJECT_LINK',
    'TEAM_ACTIVITY_READ'
)
WHERE r.code = 'TEACHER'
ON CONFLICT (role_id, permission_id) DO NOTHING;

INSERT INTO auth.role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM auth.roles r
JOIN auth.permissions p ON p.code IN (
    'TEAM_READ',
    'TEAM_CREATE',
    'TEAM_UPDATE',
    'TEAM_MEMBER_MANAGE',
    'TEAM_INVITE',
    'TEAM_INVITATION_RESPOND',
    'TEAM_PROJECT_LINK',
    'TEAM_ACTIVITY_READ'
)
WHERE r.code = 'STUDENT'
ON CONFLICT (role_id, permission_id) DO NOTHING;

INSERT INTO auth.role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM auth.roles r
JOIN auth.permissions p ON p.code IN ('TEAM_READ')
WHERE r.code = 'GUEST'
ON CONFLICT (role_id, permission_id) DO NOTHING;
