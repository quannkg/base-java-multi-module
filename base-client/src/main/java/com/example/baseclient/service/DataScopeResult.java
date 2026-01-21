package com.example.baseclient.service;

import com.example.basemodel.domain.entity.User;
import com.example.basemodel.domain.enums.DataScope;
import java.util.Set;

public record DataScopeResult(User user, DataScope scope, Set<Long> customOrgIds) {
    public static DataScopeResult all(User user) {
        return new DataScopeResult(user, DataScope.ALL, Set.of());
    }
}
