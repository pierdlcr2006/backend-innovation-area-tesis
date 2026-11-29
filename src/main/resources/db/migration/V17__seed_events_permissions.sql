INSERT INTO events.innovation_events (id, event_type, name, description, active, created_by, updated_by, created_at, updated_at) VALUES
('70000000-0000-0000-0000-000000000001', 'PITCH_COMPETITION', 'Pitch Competition', 'Institutional event for referred teams and open applications with innovation proposals', TRUE, '30000000-0000-0000-0000-000000000001', '30000000-0000-0000-0000-000000000001', NOW(), NOW()),
('70000000-0000-0000-0000-000000000002', 'INNOVATION_CHALLENGE', 'Innovation Challenge', 'Institutional event where participants propose ideas to solve specific innovation challenges', TRUE, '30000000-0000-0000-0000-000000000001', '30000000-0000-0000-0000-000000000001', NOW(), NOW())
ON CONFLICT (event_type) DO UPDATE SET
    name = EXCLUDED.name,
    description = EXCLUDED.description,
    active = EXCLUDED.active,
    updated_at = NOW();

INSERT INTO auth.permissions (id, code, module, description, active) VALUES
('20000000-0000-0000-0000-000000000070', 'EVENT_READ', 'EVENTS', 'Read institutional innovation events and editions', TRUE),
('20000000-0000-0000-0000-000000000071', 'EVENT_MANAGE', 'EVENTS', 'Manage institutional innovation events and editions', TRUE),
('20000000-0000-0000-0000-000000000072', 'CALL_READ', 'EVENTS', 'Read event calls for applications', TRUE),
('20000000-0000-0000-0000-000000000073', 'CALL_MANAGE', 'EVENTS', 'Manage event calls for applications', TRUE),
('20000000-0000-0000-0000-000000000074', 'CHALLENGE_READ', 'EVENTS', 'Read institutional event challenges', TRUE),
('20000000-0000-0000-0000-000000000075', 'CHALLENGE_MANAGE', 'EVENTS', 'Manage institutional event challenges', TRUE)
ON CONFLICT (code) DO UPDATE SET
    module = EXCLUDED.module,
    description = EXCLUDED.description,
    active = EXCLUDED.active;

INSERT INTO auth.role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM auth.roles r
JOIN auth.permissions p ON p.module = 'EVENTS'
WHERE r.code IN ('SUPER_ADMIN', 'ADMIN', 'INNOVATION_ADMIN')
ON CONFLICT (role_id, permission_id) DO NOTHING;

INSERT INTO auth.role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM auth.roles r
JOIN auth.permissions p ON p.code IN (
    'EVENT_READ',
    'EVENT_MANAGE',
    'CALL_READ',
    'CALL_MANAGE',
    'CHALLENGE_READ',
    'CHALLENGE_MANAGE'
)
WHERE r.code = 'INNOVATION_COORDINATOR'
ON CONFLICT (role_id, permission_id) DO NOTHING;

INSERT INTO auth.role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM auth.roles r
JOIN auth.permissions p ON p.code IN (
    'EVENT_READ',
    'CALL_READ',
    'CHALLENGE_READ'
)
WHERE r.code IN ('TEACHER', 'STUDENT', 'GUEST')
ON CONFLICT (role_id, permission_id) DO NOTHING;
