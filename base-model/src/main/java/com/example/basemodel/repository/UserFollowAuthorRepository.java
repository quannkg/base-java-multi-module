package com.example.basemodel.repository;

import com.example.basemodel.domain.entity.UserFollowAuthor;
import com.example.basemodel.domain.entity.UserFollowAuthorId;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserFollowAuthorRepository extends JpaRepository<UserFollowAuthor, UserFollowAuthorId> {
    long countByAuthorId(Long authorId);
    List<UserFollowAuthor> findByAuthorId(Long authorId);
}
