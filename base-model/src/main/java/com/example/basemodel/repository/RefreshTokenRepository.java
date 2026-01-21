package com.example.basemodel.repository;

import com.example.basemodel.domain.entity.RefreshToken;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    Optional<RefreshToken> findByToken(String token);
    void deleteByToken(String token);
    List<RefreshToken> findByUserId(Long userId);
    void deleteByExpiresAtBefore(Instant cutoff);
}

