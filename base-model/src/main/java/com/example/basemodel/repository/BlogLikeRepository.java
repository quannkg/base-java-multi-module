package com.example.basemodel.repository;

import com.example.basemodel.domain.entity.BlogLike;
import com.example.basemodel.domain.entity.BlogLikeId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BlogLikeRepository extends JpaRepository<BlogLike, BlogLikeId> {
    long countByBlogId(Long blogId);
}
