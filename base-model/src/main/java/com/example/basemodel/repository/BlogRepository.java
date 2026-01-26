package com.example.basemodel.repository;

import com.example.basemodel.domain.entity.Blog;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BlogRepository extends JpaRepository<Blog, Long> {
    Optional<Blog> findBySlug(String slug);
    boolean existsBySlugAndIdNot(String slug, Long id);
    boolean existsBySlug(String slug);
    Page<Blog> findByTitleContainingIgnoreCaseOrSummaryContainingIgnoreCase(
        String titleKeyword, String summaryKeyword, Pageable pageable);
}
