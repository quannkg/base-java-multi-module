CREATE TABLE IF NOT EXISTS permission_groups (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    code VARCHAR(64) NOT NULL UNIQUE,
    name VARCHAR(128) NOT NULL,
    description VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS permissions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    code VARCHAR(128) NOT NULL UNIQUE,
    name VARCHAR(128) NOT NULL,
    description VARCHAR(255),
    permission_group_id BIGINT NOT NULL,
    CONSTRAINT fk_permission_group FOREIGN KEY (permission_group_id) REFERENCES permission_groups (id)
);

CREATE TABLE IF NOT EXISTS user_groups (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    code VARCHAR(64) NOT NULL UNIQUE,
    name VARCHAR(128) NOT NULL,
    description VARCHAR(255),
    data_scope VARCHAR(32) NOT NULL,
    menu_scope VARCHAR(32) NOT NULL
);

CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(128) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(255),
    email VARCHAR(255),
    phone VARCHAR(64),
    role VARCHAR(32) NOT NULL,
    org_id BIGINT,
    status VARCHAR(32) DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS user_group_users (
    user_group_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    PRIMARY KEY (user_group_id, user_id),
    CONSTRAINT fk_ugu_group FOREIGN KEY (user_group_id) REFERENCES user_groups (id),
    CONSTRAINT fk_ugu_user FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE TABLE IF NOT EXISTS user_group_permissions (
    user_group_id BIGINT NOT NULL,
    permission_id BIGINT NOT NULL,
    PRIMARY KEY (user_group_id, permission_id),
    CONSTRAINT fk_ugp_group FOREIGN KEY (user_group_id) REFERENCES user_groups (id),
    CONSTRAINT fk_ugp_permission FOREIGN KEY (permission_id) REFERENCES permissions (id)
);

CREATE TABLE IF NOT EXISTS menus (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    code VARCHAR(64) NOT NULL UNIQUE,
    name VARCHAR(128) NOT NULL,
    path VARCHAR(255),
    icon VARCHAR(128),
    sort_order INT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS user_group_menus (
    user_group_id BIGINT NOT NULL,
    menu_id BIGINT NOT NULL,
    PRIMARY KEY (user_group_id, menu_id),
    CONSTRAINT fk_ugm_group FOREIGN KEY (user_group_id) REFERENCES user_groups (id),
    CONSTRAINT fk_ugm_menu FOREIGN KEY (menu_id) REFERENCES menus (id)
);

CREATE TABLE IF NOT EXISTS group_org_scope (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_group_id BIGINT NOT NULL,
    org_id BIGINT NOT NULL,
    UNIQUE KEY uq_group_org (user_group_id, org_id),
    CONSTRAINT fk_gos_group FOREIGN KEY (user_group_id) REFERENCES user_groups (id)
);

CREATE TABLE IF NOT EXISTS refresh_tokens (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    token VARCHAR(512) NOT NULL UNIQUE,
    expires_at TIMESTAMP NOT NULL,
    revoked BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_refresh_user FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE TABLE IF NOT EXISTS assets (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    code VARCHAR(64) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    description VARCHAR(512),
    org_id BIGINT NOT NULL,
    created_by BIGINT NOT NULL,
    updated_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS notifications (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    title VARCHAR(255),
    content TEXT,
    status VARCHAR(32) DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    delivered_at TIMESTAMP NULL,
    CONSTRAINT fk_notifications_user FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE INDEX idx_users_role ON users (role);
CREATE INDEX idx_assets_org ON assets (org_id);
CREATE INDEX idx_notifications_user ON notifications (user_id);

