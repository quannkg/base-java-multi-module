package com.example.basemodel.repository;

import com.example.basemodel.domain.entity.UserGroup;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserGroupRepository extends JpaRepository<UserGroup, Long> {
    Optional<UserGroup> findByCode(String code);
}

