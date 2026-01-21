package com.example.baseclient.service;

import com.example.baseclient.service.impl.DataScopeServiceImpl;
import com.example.basemodel.domain.entity.User;
import com.example.basemodel.domain.entity.UserGroup;
import com.example.basemodel.domain.enums.DataScope;
import com.example.basemodel.domain.enums.RoleType;
import com.example.basemodel.exception.NotFoundException;
import com.example.basemodel.repository.UserRepository;
import java.util.HashSet;
import java.util.Set;
import org.springframework.stereotype.Service;

@Service
public class DataScopeService implements DataScopeServiceImpl {

    private final UserRepository userRepository;

    public DataScopeService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public DataScopeResult resolve(Long userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new NotFoundException("User not found"));
        if (user.getRole() == RoleType.SUPER_ADMIN) {
            return DataScopeResult.all(user);
        }
        DataScope highestScope = DataScope.SELF;
        Set<Long> customOrgIds = new HashSet<>();

        for (UserGroup group : user.getGroups()) {
            if (group.getDataScope() == DataScope.ALL) {
                highestScope = DataScope.ALL;
                break;
            } else if (group.getDataScope() == DataScope.ORG && highestScope != DataScope.ALL) {
                highestScope = DataScope.ORG;
            } else if (group.getDataScope() == DataScope.CUSTOM && highestScope != DataScope.ALL && highestScope != DataScope.ORG) {
                highestScope = DataScope.CUSTOM;
                group.getCustomOrgScopes().forEach(scope -> customOrgIds.add(scope.getOrgId()));
            }
        }

        return new DataScopeResult(user, highestScope, customOrgIds);
    }
}
