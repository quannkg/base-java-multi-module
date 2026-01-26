CREATE TABLE IF NOT EXISTS user_profiles (
    user_id BIGINT PRIMARY KEY,
    display_name VARCHAR(255),
    pen_name VARCHAR(255),
    avatar_url VARCHAR(512),
    bio TEXT,
    total_posts INT DEFAULT 0,
    follower_count INT DEFAULT 0,
    following_count INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_user_profile_user FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE TABLE IF NOT EXISTS user_login_attempts (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL UNIQUE,
    failed_attempts INT DEFAULT 0,
    last_failed_at TIMESTAMP NULL,
    locked_until TIMESTAMP NULL,
    unlock_token VARCHAR(128),
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_login_attempt_user FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE TABLE IF NOT EXISTS blogs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    author_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    slug VARCHAR(255) NOT NULL UNIQUE,
    summary VARCHAR(512),
    status ENUM('DRAFT','PUBLISHED','ARCHIVED') NOT NULL DEFAULT 'DRAFT',
    published_at TIMESTAMP NULL,
    cover_image VARCHAR(512),
    like_count INT DEFAULT 0,
    comment_count INT DEFAULT 0,
    view_count BIGINT DEFAULT 0,
    last_version INT DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_blog_author FOREIGN KEY (author_id) REFERENCES users (id)
);

CREATE TABLE IF NOT EXISTS blog_versions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    blog_id BIGINT NOT NULL,
    version_number INT NOT NULL,
    content LONGTEXT,
    status ENUM('DRAFT','PUBLISHED') NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT NOT NULL,
    CONSTRAINT fk_blog_version_blog FOREIGN KEY (blog_id) REFERENCES blogs (id),
    CONSTRAINT fk_blog_version_author FOREIGN KEY (created_by) REFERENCES users (id),
    UNIQUE KEY uq_blog_version (blog_id, version_number)
);

CREATE TABLE IF NOT EXISTS blog_media (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    blog_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    media_type ENUM('COVER','THUMBNAIL','INLINE') NOT NULL,
    object_key VARCHAR(512) NOT NULL,
    url VARCHAR(512),
    sort_order INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_media_blog FOREIGN KEY (blog_id) REFERENCES blogs (id),
    CONSTRAINT fk_media_user FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE TABLE IF NOT EXISTS blog_tags (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(128) NOT NULL,
    slug VARCHAR(128) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS blog_categories (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(128) NOT NULL,
    slug VARCHAR(128) NOT NULL UNIQUE,
    description VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS blog_tag_mappings (
    blog_id BIGINT NOT NULL,
    tag_id BIGINT NOT NULL,
    PRIMARY KEY (blog_id, tag_id),
    CONSTRAINT fk_blog_tag_blog FOREIGN KEY (blog_id) REFERENCES blogs (id),
    CONSTRAINT fk_blog_tag_tag FOREIGN KEY (tag_id) REFERENCES blog_tags (id)
);

CREATE TABLE IF NOT EXISTS blog_category_mappings (
    blog_id BIGINT NOT NULL,
    category_id BIGINT NOT NULL,
    PRIMARY KEY (blog_id, category_id),
    CONSTRAINT fk_blog_category_blog FOREIGN KEY (blog_id) REFERENCES blogs (id),
    CONSTRAINT fk_blog_category FOREIGN KEY (category_id) REFERENCES blog_categories (id)
);

CREATE TABLE IF NOT EXISTS blog_likes (
    blog_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (blog_id, user_id),
    CONSTRAINT fk_blog_like_blog FOREIGN KEY (blog_id) REFERENCES blogs (id),
    CONSTRAINT fk_blog_like_user FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE TABLE IF NOT EXISTS blog_comments (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    blog_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    parent_id BIGINT NULL,
    content TEXT NOT NULL,
    status ENUM('ACTIVE','PENDING','DELETED') NOT NULL DEFAULT 'ACTIVE',
    like_count INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_blog_comment_blog FOREIGN KEY (blog_id) REFERENCES blogs (id),
    CONSTRAINT fk_blog_comment_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_blog_comment_parent FOREIGN KEY (parent_id) REFERENCES blog_comments (id)
);

CREATE TABLE IF NOT EXISTS user_follow_authors (
    follower_id BIGINT NOT NULL,
    author_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (follower_id, author_id),
    CONSTRAINT fk_follow_author_follower FOREIGN KEY (follower_id) REFERENCES users (id),
    CONSTRAINT fk_follow_author_author FOREIGN KEY (author_id) REFERENCES users (id)
);

CREATE TABLE IF NOT EXISTS user_follow_blogs (
    follower_id BIGINT NOT NULL,
    blog_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (follower_id, blog_id),
    CONSTRAINT fk_follow_blog_follower FOREIGN KEY (follower_id) REFERENCES users (id),
    CONSTRAINT fk_follow_blog FOREIGN KEY (blog_id) REFERENCES blogs (id)
);

CREATE INDEX idx_blogs_author ON blogs (author_id);
CREATE INDEX idx_blogs_status ON blogs (status);
CREATE INDEX idx_blog_media_blog ON blog_media (blog_id);
CREATE INDEX idx_blog_comments_blog ON blog_comments (blog_id);
CREATE INDEX idx_blog_comments_parent ON blog_comments (parent_id);
CREATE INDEX idx_follow_author_author ON user_follow_authors (author_id);
CREATE INDEX idx_follow_blog_blog ON user_follow_blogs (blog_id);
