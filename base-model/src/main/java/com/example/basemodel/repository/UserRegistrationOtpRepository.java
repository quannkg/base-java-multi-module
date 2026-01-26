package com.example.basemodel.repository;

import com.example.basemodel.domain.entity.UserRegistrationOtp;
import com.example.basemodel.domain.enums.RegistrationOtpStatus;
import java.time.Instant;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserRegistrationOtpRepository extends JpaRepository<UserRegistrationOtp, String> {

    Optional<UserRegistrationOtp> findByVerificationIdAndStatus(String verificationId, RegistrationOtpStatus status);

    boolean existsByUsernameAndStatus(String username, RegistrationOtpStatus status);

    boolean existsByEmailAndStatus(String email, RegistrationOtpStatus status);

    @Modifying(clearAutomatically = true)
    @Query("delete from UserRegistrationOtp o where o.expiresAt < :cutoff")
    void deleteExpired(@Param("cutoff") Instant cutoff);
}
