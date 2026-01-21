package com.example.basemodel.repository;

import com.example.basemodel.domain.entity.PermissionGroup;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PermissionGroupRepository extends JpaRepository<PermissionGroup, Long> {
    Optional<PermissionGroup> findByCode(String code);
}

