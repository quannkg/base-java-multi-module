package com.example.basemodel.repository;

import com.example.basemodel.domain.entity.BlogTag;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BlogTagRepository extends JpaRepository<BlogTag, Long> {
    Optional<BlogTag> findBySlug(String slug);
}
