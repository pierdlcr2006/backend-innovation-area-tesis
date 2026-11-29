ALTER TABLE auth.users
    ADD COLUMN first_name VARCHAR(90) NOT NULL DEFAULT 'N/A',
    ADD COLUMN last_name VARCHAR(90) NOT NULL DEFAULT 'N/A',
    ADD COLUMN personal_email VARCHAR(180),
    ADD COLUMN phone VARCHAR(30),
    ADD COLUMN photo_url VARCHAR(500),
    ADD COLUMN campus_code VARCHAR(40),
    ADD COLUMN career_code VARCHAR(40),
    ADD COLUMN area_code VARCHAR(40),
    ADD COLUMN user_type VARCHAR(30) NOT NULL DEFAULT 'STAFF';

UPDATE auth.users
SET
    first_name = COALESCE(NULLIF(SPLIT_PART(full_name, ' ', 1), ''), 'N/A'),
    last_name = CASE
        WHEN POSITION(' ' IN full_name) > 0 THEN SUBSTRING(full_name FROM POSITION(' ' IN full_name) + 1)
        ELSE 'N/A'
    END;

UPDATE auth.users
SET user_type = 'ADMIN'
WHERE id IN (
    SELECT ur.user_id
    FROM auth.user_roles ur
    JOIN auth.roles r ON r.id = ur.role_id
    WHERE r.code IN ('SUPER_ADMIN', 'INNOVATION_ADMIN')
);
