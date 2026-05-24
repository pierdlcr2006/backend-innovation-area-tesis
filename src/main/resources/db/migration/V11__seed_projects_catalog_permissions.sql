INSERT INTO projects.innovation_lines (id, code, name, description, active, created_at, updated_at) VALUES
('40000000-0000-0000-0000-000000000001', 'EDTECH', 'Educational Technology', 'Digital learning, academic innovation and education technology initiatives', TRUE, NOW(), NOW()),
('40000000-0000-0000-0000-000000000002', 'INDUSTRY_4_0', 'Industry 4.0', 'Automation, IoT, robotics, data and smart industry initiatives', TRUE, NOW(), NOW()),
('40000000-0000-0000-0000-000000000003', 'SUSTAINABILITY', 'Sustainability', 'Environmental, circular economy and sustainable development initiatives', TRUE, NOW(), NOW()),
('40000000-0000-0000-0000-000000000004', 'ENTREPRENEURSHIP', 'Entrepreneurship', 'Incubation, startups and institutional entrepreneurship initiatives', TRUE, NOW(), NOW()),
('40000000-0000-0000-0000-000000000005', 'SOCIAL_INNOVATION', 'Social Innovation', 'Community impact, inclusion and social transformation initiatives', TRUE, NOW(), NOW())
ON CONFLICT (code) DO UPDATE SET
    name = EXCLUDED.name,
    description = EXCLUDED.description,
    active = EXCLUDED.active,
    updated_at = NOW();

INSERT INTO auth.permissions (id, code, module, description, active) VALUES
('20000000-0000-0000-0000-000000000009', 'PROJECT_READ', 'PROJECTS', 'Read innovation projects', TRUE),
('20000000-0000-0000-0000-000000000010', 'PROJECT_CREATE', 'PROJECTS', 'Create innovation projects', TRUE),
('20000000-0000-0000-0000-000000000011', 'PROJECT_UPDATE', 'PROJECTS', 'Update innovation projects', TRUE),
('20000000-0000-0000-0000-000000000012', 'PROJECT_APPROVE', 'PROJECTS', 'Approve innovation projects', TRUE),
('20000000-0000-0000-0000-000000000020', 'PROJECT_DELETE', 'PROJECTS', 'Logically delete innovation projects', TRUE),
('20000000-0000-0000-0000-000000000021', 'PROJECT_SUBMIT', 'PROJECTS', 'Submit innovation projects', TRUE),
('20000000-0000-0000-0000-000000000022', 'PROJECT_REVIEW', 'PROJECTS', 'Review innovation projects', TRUE),
('20000000-0000-0000-0000-000000000023', 'PROJECT_REJECT', 'PROJECTS', 'Reject innovation projects', TRUE),
('20000000-0000-0000-0000-000000000024', 'PROJECT_ARCHIVE', 'PROJECTS', 'Archive innovation projects', TRUE),
('20000000-0000-0000-0000-000000000025', 'PROJECT_MEMBER_MANAGE', 'PROJECTS', 'Manage project members, mentors and reviewers', TRUE),
('20000000-0000-0000-0000-000000000026', 'PROJECT_DOCUMENT_MANAGE', 'PROJECTS', 'Manage project documents and evidence metadata', TRUE),
('20000000-0000-0000-0000-000000000027', 'PROJECT_COMMENT_CREATE', 'PROJECTS', 'Create project comments', TRUE),
('20000000-0000-0000-0000-000000000028', 'PROJECT_EVALUATE', 'PROJECTS', 'Evaluate innovation projects', TRUE),
('20000000-0000-0000-0000-000000000029', 'PROJECT_KPI_READ', 'PROJECTS', 'Read project KPIs', TRUE),
('20000000-0000-0000-0000-000000000030', 'PROJECT_TIMELINE_READ', 'PROJECTS', 'Read project timeline', TRUE),
('20000000-0000-0000-0000-000000000031', 'PROJECT_KPI_MANAGE', 'PROJECTS', 'Manage project KPIs', TRUE)
ON CONFLICT (code) DO UPDATE SET
    module = EXCLUDED.module,
    description = EXCLUDED.description,
    active = EXCLUDED.active;

INSERT INTO auth.role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM auth.roles r
JOIN auth.permissions p ON p.module = 'PROJECTS'
WHERE r.code IN ('SUPER_ADMIN', 'ADMIN', 'INNOVATION_ADMIN')
ON CONFLICT (role_id, permission_id) DO NOTHING;

INSERT INTO auth.role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM auth.roles r
JOIN auth.permissions p ON p.code IN (
    'PROJECT_READ',
    'PROJECT_CREATE',
    'PROJECT_UPDATE',
    'PROJECT_SUBMIT',
    'PROJECT_REVIEW',
    'PROJECT_APPROVE',
    'PROJECT_REJECT',
    'PROJECT_ARCHIVE',
    'PROJECT_MEMBER_MANAGE',
    'PROJECT_DOCUMENT_MANAGE',
    'PROJECT_COMMENT_CREATE',
    'PROJECT_EVALUATE',
    'PROJECT_KPI_READ',
    'PROJECT_KPI_MANAGE',
    'PROJECT_TIMELINE_READ'
)
WHERE r.code = 'INNOVATION_COORDINATOR'
ON CONFLICT (role_id, permission_id) DO NOTHING;

INSERT INTO auth.role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM auth.roles r
JOIN auth.permissions p ON p.code IN (
    'PROJECT_READ',
    'PROJECT_CREATE',
    'PROJECT_UPDATE',
    'PROJECT_DOCUMENT_MANAGE',
    'PROJECT_COMMENT_CREATE',
    'PROJECT_EVALUATE',
    'PROJECT_TIMELINE_READ'
)
WHERE r.code = 'TEACHER'
ON CONFLICT (role_id, permission_id) DO NOTHING;

INSERT INTO auth.role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM auth.roles r
JOIN auth.permissions p ON p.code IN (
    'PROJECT_READ',
    'PROJECT_CREATE',
    'PROJECT_UPDATE',
    'PROJECT_SUBMIT',
    'PROJECT_DOCUMENT_MANAGE',
    'PROJECT_COMMENT_CREATE',
    'PROJECT_TIMELINE_READ'
)
WHERE r.code = 'STUDENT'
ON CONFLICT (role_id, permission_id) DO NOTHING;

INSERT INTO auth.role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM auth.roles r
JOIN auth.permissions p ON p.code IN ('PROJECT_READ')
WHERE r.code = 'GUEST'
ON CONFLICT (role_id, permission_id) DO NOTHING;
