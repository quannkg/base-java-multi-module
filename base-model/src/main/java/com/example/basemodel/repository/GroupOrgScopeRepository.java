package com.example.basemodel.repository;

import com.example.basemodel.domain.entity.GroupOrgScope;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GroupOrgScopeRepository extends JpaRepository<GroupOrgScope, Long> {
    List<GroupOrgScope> findByUserGroupId(Long userGroupId);
    void deleteByUserGroupId(Long userGroupId);
}

