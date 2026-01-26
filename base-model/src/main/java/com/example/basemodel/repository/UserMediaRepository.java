package com.example.basemodel.repository;

import com.example.basemodel.domain.entity.UserMedia;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserMediaRepository extends JpaRepository<UserMedia, Long> {
    Page<UserMedia> findByOwnerIdOrderByCreatedAtDesc(Long ownerId, Pageable pageable);
    Optional<UserMedia> findByOwnerIdAndObjectKey(Long ownerId, String objectKey);
}
