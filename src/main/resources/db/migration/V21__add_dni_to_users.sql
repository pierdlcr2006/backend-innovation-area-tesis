ALTER TABLE auth.users
    ADD COLUMN IF NOT EXISTS dni VARCHAR(12);

CREATE UNIQUE INDEX IF NOT EXISTS ux_users_dni
    ON auth.users (dni)
    WHERE dni IS NOT NULL;
