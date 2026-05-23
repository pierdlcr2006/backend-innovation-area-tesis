CREATE TABLE auth.roles (
    id UUID PRIMARY KEY,
    code VARCHAR(60) NOT NULL,
    name VARCHAR(120) NOT NULL,
    description VARCHAR(250),
    active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE auth.permissions (
    id UUID PRIMARY KEY,
    code VARCHAR(80) NOT NULL,
    module VARCHAR(80) NOT NULL,
    description VARCHAR(250),
    active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE auth.user_roles (
    user_id UUID NOT NULL,
    role_id UUID NOT NULL,
    PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_auth_user_roles_user FOREIGN KEY (user_id) REFERENCES auth.users (id),
    CONSTRAINT fk_auth_user_roles_role FOREIGN KEY (role_id) REFERENCES auth.roles (id)
);

CREATE TABLE auth.role_permissions (
    role_id UUID NOT NULL,
    permission_id UUID NOT NULL,
    PRIMARY KEY (role_id, permission_id),
    CONSTRAINT fk_auth_role_permissions_role FOREIGN KEY (role_id) REFERENCES auth.roles (id),
    CONSTRAINT fk_auth_role_permissions_permission FOREIGN KEY (permission_id) REFERENCES auth.permissions (id)
);

CREATE UNIQUE INDEX ux_auth_roles_code ON auth.roles (code);
CREATE UNIQUE INDEX ux_auth_permissions_code ON auth.permissions (code);
CREATE INDEX ix_auth_permissions_module ON auth.permissions (module);
