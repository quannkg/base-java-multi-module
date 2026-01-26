package com.example.basemodel.repository;

import com.example.basemodel.domain.entity.UserFollowBlog;
import com.example.basemodel.domain.entity.UserFollowBlogId;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserFollowBlogRepository extends JpaRepository<UserFollowBlog, UserFollowBlogId> {
    long countByBlogId(Long blogId);
    List<UserFollowBlog> findByBlogId(Long blogId);
}
