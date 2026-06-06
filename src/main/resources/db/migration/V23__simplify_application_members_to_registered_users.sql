ALTER TABLE applications.application_members
    DROP CONSTRAINT IF EXISTS chk_application_members_role;

ALTER TABLE applications.application_members
    DROP CONSTRAINT IF EXISTS chk_application_members_dni_exact_8_digits;

ALTER TABLE applications.application_members
    DROP CONSTRAINT IF EXISTS chk_application_members_phone_exact_9_digits;

DROP INDEX IF EXISTS applications.ix_application_members_dni;

DELETE FROM applications.application_members current_member
USING applications.application_members duplicated_member
WHERE current_member.application_id = duplicated_member.application_id
  AND current_member.user_id = duplicated_member.user_id
  AND current_member.id > duplicated_member.id;

ALTER TABLE applications.application_members
    DROP COLUMN IF EXISTS role,
    DROP COLUMN IF EXISTS first_name,
    DROP COLUMN IF EXISTS last_name,
    DROP COLUMN IF EXISTS institutional_email,
    DROP COLUMN IF EXISTS personal_email,
    DROP COLUMN IF EXISTS dni,
    DROP COLUMN IF EXISTS phone,
    DROP COLUMN IF EXISTS campus_code,
    DROP COLUMN IF EXISTS career_code;

CREATE UNIQUE INDEX IF NOT EXISTS ux_application_members_application_user
    ON applications.application_members(application_id, user_id);
