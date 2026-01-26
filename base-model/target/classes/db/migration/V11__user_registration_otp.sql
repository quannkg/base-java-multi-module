CREATE TABLE IF NOT EXISTS user_registration_otps (
    verification_id VARCHAR(36) PRIMARY KEY,
    username VARCHAR(128) NOT NULL,
    email VARCHAR(255) NOT NULL,
    full_name VARCHAR(255),
    password_hash VARCHAR(255) NOT NULL,
    otp_code VARCHAR(16) NOT NULL,
    status ENUM('PENDING','VERIFIED','EXPIRED') NOT NULL,
    attempts INT DEFAULT 0,
    max_attempts INT DEFAULT 5,
    expires_at TIMESTAMP NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
    );


CREATE INDEX idx_reg_otp_username ON user_registration_otps (username);
CREATE INDEX idx_reg_otp_email ON user_registration_otps (email);
CREATE INDEX idx_reg_otp_status ON user_registration_otps (status);
