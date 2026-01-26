package com.example.basemodel.repository;

import com.example.basemodel.domain.entity.BlogComment;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BlogCommentRepository extends JpaRepository<BlogComment, Long> {
    Page<BlogComment> findByBlogIdAndParentIsNullOrderByCreatedAtDesc(Long blogId, Pageable pageable);
    List<BlogComment> findByParentIdOrderByCreatedAtAsc(Long parentId);
}
