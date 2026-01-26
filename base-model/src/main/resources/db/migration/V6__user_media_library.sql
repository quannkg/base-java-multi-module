CREATE TABLE user_media_library (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    object_key VARCHAR(512) NOT NULL UNIQUE,
    url VARCHAR(512),
    original_filename VARCHAR(255),
    content_type VARCHAR(128),
    size BIGINT DEFAULT 0,
    status VARCHAR(32) DEFAULT 'READY',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_user_media_user FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE INDEX idx_user_media_user ON user_media_library (user_id);
