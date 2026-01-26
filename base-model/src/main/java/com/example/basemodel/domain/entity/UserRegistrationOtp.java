package com.example.basemodel.domain.entity;

import com.example.basemodel.domain.enums.RegistrationOtpStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Entity
@Table(name = "user_registration_otps")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class UserRegistrationOtp {

    @Id
    @Column(name = "verification_id", length = 36)
    private String verificationId;

    @Column(nullable = false, length = 128)
    private String username;

    @Column(nullable = false, length = 255)
    private String email;

    @Column(length = 255)
    private String fullName;

    @Column(nullable = false, length = 255)
    private String passwordHash;

    @Column(nullable = false, length = 16)
    private String otpCode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private RegistrationOtpStatus status;

    @Builder.Default
    private Integer attempts = 0;

    @Builder.Default
    private Integer maxAttempts = 5;

    @Column(nullable = false)
    private Instant expiresAt;

    @CreatedDate
    private Instant createdAt;

    @LastModifiedDate
    private Instant updatedAt;
}
