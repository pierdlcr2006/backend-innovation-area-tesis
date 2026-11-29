ALTER TABLE auth.users
    ALTER COLUMN dni TYPE VARCHAR(8);

UPDATE auth.users
   SET phone = NULL
 WHERE phone IS NOT NULL
   AND phone !~ '^[0-9]{9}$';

ALTER TABLE auth.users
    ALTER COLUMN phone TYPE VARCHAR(9);

ALTER TABLE applications.application_members
    ALTER COLUMN dni TYPE VARCHAR(8);

ALTER TABLE applications.application_members
    ALTER COLUMN phone TYPE VARCHAR(9);

ALTER TABLE auth.users
    ADD CONSTRAINT chk_users_dni_exact_8_digits
    CHECK (dni IS NULL OR dni ~ '^[0-9]{8}$') NOT VALID;

ALTER TABLE auth.users
    ADD CONSTRAINT chk_users_phone_exact_9_digits
    CHECK (phone IS NULL OR phone ~ '^[0-9]{9}$') NOT VALID;

ALTER TABLE applications.application_members
    ADD CONSTRAINT chk_application_members_dni_exact_8_digits
    CHECK (dni ~ '^[0-9]{8}$') NOT VALID;

ALTER TABLE applications.application_members
    ADD CONSTRAINT chk_application_members_phone_exact_9_digits
    CHECK (phone ~ '^[0-9]{9}$') NOT VALID;
