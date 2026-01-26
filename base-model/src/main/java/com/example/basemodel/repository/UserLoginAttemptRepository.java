package com.example.basemodel.repository;

import com.example.basemodel.domain.entity.UserLoginAttempt;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserLoginAttemptRepository extends JpaRepository<UserLoginAttempt, Long> {
    Optional<UserLoginAttempt> findByUserId(Long userId);
}
