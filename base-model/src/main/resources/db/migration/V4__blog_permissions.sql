INSERT INTO permission_groups (code, name, description)
VALUES ('BLOG', 'Blog', 'Blog management')
ON DUPLICATE KEY UPDATE name = VALUES(name);

INSERT INTO permissions (code, name, description, permission_group_id)
VALUES ('BLOG:READ', 'Read Blogs', 'View blog posts', (SELECT id FROM permission_groups WHERE code = 'BLOG')),
       ('BLOG:WRITE', 'Write Blogs', 'Create and manage blogs', (SELECT id FROM permission_groups WHERE code = 'BLOG'))
ON DUPLICATE KEY UPDATE name = VALUES(name);

INSERT INTO user_group_permissions (user_group_id, permission_id)
SELECT ug.id, p.id
FROM user_groups ug
JOIN permissions p ON p.code IN ('BLOG:READ', 'BLOG:WRITE')
WHERE ug.code IN ('G_SUPER_ALL', 'G_ADMIN_ORG')
ON DUPLICATE KEY UPDATE permission_id = permission_id;

INSERT INTO user_group_permissions (user_group_id, permission_id)
SELECT ug.id, p.id
FROM user_groups ug
JOIN permissions p ON p.code = 'BLOG:READ'
WHERE ug.code = 'G_USER_SELF'
ON DUPLICATE KEY UPDATE permission_id = permission_id;
