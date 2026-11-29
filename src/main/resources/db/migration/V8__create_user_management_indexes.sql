CREATE INDEX ix_auth_users_user_type ON auth.users (user_type);
CREATE INDEX ix_auth_users_campus_code ON auth.users (campus_code);
CREATE INDEX ix_auth_users_career_code ON auth.users (career_code);
CREATE INDEX ix_auth_users_area_code ON auth.users (area_code);
CREATE INDEX ix_auth_users_full_name_lower ON auth.users (LOWER(full_name));
CREATE INDEX ix_auth_users_first_last_name_lower ON auth.users (LOWER(first_name), LOWER(last_name));
