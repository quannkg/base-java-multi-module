package com.example.basemodel.repository;

import com.example.basemodel.domain.entity.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);

    @EntityGraph(attributePaths = {"groups", "groups.menus", "groups.permissions", "groups.customOrgScopes"})
    Optional<User> findWithGroupsById(Long id);
}
