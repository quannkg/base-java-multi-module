package com.example.basemodel.repository;

import com.example.basemodel.domain.entity.BlogMedia;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BlogMediaRepository extends JpaRepository<BlogMedia, Long> {
    List<BlogMedia> findByBlogId(Long blogId);
}
