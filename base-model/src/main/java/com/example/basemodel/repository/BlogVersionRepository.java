package com.example.basemodel.repository;

import com.example.basemodel.domain.entity.BlogVersion;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BlogVersionRepository extends JpaRepository<BlogVersion, Long> {
    List<BlogVersion> findByBlogIdOrderByVersionNumberDesc(Long blogId);
}
