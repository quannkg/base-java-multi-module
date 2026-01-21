INSERT INTO permission_groups (code, name, description)
VALUES ('AUTH', 'Authentication', 'Auth permissions'),
       ('ASSET', 'Asset', 'Asset management'),
       ('ADMIN', 'Administration', 'Admin permissions')
ON DUPLICATE KEY UPDATE name = VALUES(name);

INSERT INTO permissions (code, name, description, permission_group_id)
VALUES ('ASSET:READ', 'Read Assets', 'Read asset data', (SELECT id FROM permission_groups WHERE code = 'ASSET')),
       ('ASSET:WRITE', 'Write Assets', 'Manage asset data', (SELECT id FROM permission_groups WHERE code = 'ASSET')),
       ('ADMIN:USER:VIEW', 'Manage Users', 'Manage users', (SELECT id FROM permission_groups WHERE code = 'ADMIN')),
       ('ADMIN:GROUP:MANAGE', 'Manage Groups', 'Manage groups', (SELECT id FROM permission_groups WHERE code = 'ADMIN')),
        ('ADMIN:MENU:MANAGE', 'Manage Menus', 'Manage menus', (SELECT id FROM permission_groups WHERE code = 'ADMIN')),
        ('ADMIN:PERMISSION:MANAGE', 'Manage Permissions', 'Manage permissions', (SELECT id FROM permission_groups WHERE code = 'ADMIN'))
ON DUPLICATE KEY UPDATE name = VALUES(name);

INSERT INTO user_groups (code, name, description, data_scope, menu_scope)
VALUES ('G_SUPER_ALL', 'Super Administrators', 'Full access', 'ALL', 'ALL'),
       ('G_ADMIN_ORG', 'Org Admins', 'Admin within org', 'ORG', 'ALL'),
       ('G_USER_SELF', 'Self Users', 'Users limited to self data', 'SELF', 'CUSTOM')
ON DUPLICATE KEY UPDATE name = VALUES(name);

INSERT INTO menus (code, name, path, icon, sort_order)
VALUES ('DASHBOARD', 'Dashboard', '/dashboard', 'dashboard', 1),
       ('ADMIN_USERS', 'Users', '/admin/users', 'users', 2),
       ('ASSET_LIST', 'Assets', '/assets', 'assets', 3)
ON DUPLICATE KEY UPDATE name = VALUES(name);

INSERT INTO user_group_menus (user_group_id, menu_id)
SELECT ug.id, m.id
FROM user_groups ug
JOIN menus m ON m.code IN ('DASHBOARD', 'ADMIN_USERS', 'ASSET_LIST')
WHERE ug.code IN ('G_SUPER_ALL', 'G_ADMIN_ORG')
ON DUPLICATE KEY UPDATE menu_id = menu_id;

INSERT INTO user_group_menus (user_group_id, menu_id)
SELECT ug.id, m.id
FROM user_groups ug
JOIN menus m ON m.code = 'ASSET_LIST'
WHERE ug.code = 'G_USER_SELF'
ON DUPLICATE KEY UPDATE menu_id = menu_id;

INSERT INTO user_group_permissions (user_group_id, permission_id)
SELECT ug.id, p.id
FROM user_groups ug
JOIN permissions p ON 1=1
WHERE ug.code = 'G_SUPER_ALL'
ON DUPLICATE KEY UPDATE permission_id = permission_id;

INSERT INTO user_group_permissions (user_group_id, permission_id)
SELECT ug.id, p.id
FROM user_groups ug
JOIN permissions p ON p.code IN ('ADMIN:USER:VIEW', 'ADMIN:GROUP:MANAGE', 'ADMIN:MENU:MANAGE', 'ASSET:READ', 'ASSET:WRITE')
WHERE ug.code = 'G_ADMIN_ORG'
ON DUPLICATE KEY UPDATE permission_id = permission_id;

INSERT INTO user_group_permissions (user_group_id, permission_id)
SELECT ug.id, p.id
FROM user_groups ug
JOIN permissions p ON p.code = 'ASSET:READ'
WHERE ug.code = 'G_USER_SELF'
ON DUPLICATE KEY UPDATE permission_id = permission_id;

INSERT INTO users (username, password, full_name, role, org_id, status)
VALUES ('superadmin', '$2b$12$0wHAos6G/McWrgrPxdDvae.h/VWLt3N8r9afwU4DHCYBU8K7NAa6q', 'Super Admin', 'SUPER_ADMIN', 1, 'ACTIVE'),
       ('admin1', '$2b$12$0wHAos6G/McWrgrPxdDvae.h/VWLt3N8r9afwU4DHCYBU8K7NAa6q', 'Admin Org 1', 'ADMIN', 100, 'ACTIVE'),
       ('user1', '$2b$12$0wHAos6G/McWrgrPxdDvae.h/VWLt3N8r9afwU4DHCYBU8K7NAa6q', 'User 1', 'USER', 100, 'ACTIVE')
ON DUPLICATE KEY UPDATE full_name = VALUES(full_name);

INSERT INTO user_group_users (user_group_id, user_id)
SELECT (SELECT id FROM user_groups WHERE code = 'G_SUPER_ALL'), (SELECT id FROM users WHERE username = 'superadmin')
ON DUPLICATE KEY UPDATE user_id = user_id;

INSERT INTO user_group_users (user_group_id, user_id)
SELECT (SELECT id FROM user_groups WHERE code = 'G_ADMIN_ORG'), (SELECT id FROM users WHERE username = 'admin1')
ON DUPLICATE KEY UPDATE user_id = user_id;

INSERT INTO user_group_users (user_group_id, user_id)
SELECT (SELECT id FROM user_groups WHERE code = 'G_USER_SELF'), (SELECT id FROM users WHERE username = 'user1')
ON DUPLICATE KEY UPDATE user_id = user_id;

