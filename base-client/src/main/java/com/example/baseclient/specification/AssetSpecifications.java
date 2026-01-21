package com.example.baseclient.specification;

import com.example.baseclient.service.DataScopeResult;
import com.example.basemodel.domain.entity.Asset;
import com.example.basemodel.domain.enums.DataScope;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class AssetSpecifications {

    public Specification<Asset> withFilters(String keyword, DataScopeResult scopeResult) {
        return (root, query, cb) -> {
            var predicates = new ArrayList<Predicate>();
            if (StringUtils.hasText(keyword)) {
                predicates.add(cb.like(cb.lower(root.get("name")), "%" + keyword.toLowerCase() + "%"));
            }
            applyDataScope(predicates, root, cb, scopeResult);
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private void applyDataScope(java.util.List<Predicate> predicates,
                                jakarta.persistence.criteria.Root<Asset> root,
                                jakarta.persistence.criteria.CriteriaBuilder cb,
                                DataScopeResult result) {
        DataScope scope = result.scope();
        if (scope == DataScope.ALL) {
            return;
        } else if (scope == DataScope.ORG) {
            predicates.add(cb.equal(root.get("orgId"), result.user().getOrgId()));
        } else if (scope == DataScope.CUSTOM) {
            predicates.add(root.get("orgId").in(result.customOrgIds()));
        } else {
            predicates.add(cb.equal(root.get("createdBy"), result.user()));
        }
    }
}

