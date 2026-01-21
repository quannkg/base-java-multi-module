package com.example.baseclient.mapper;

import com.example.basemodel.domain.entity.Asset;
import com.example.basemodel.dto.asset.AssetRequest;
import com.example.basemodel.dto.asset.AssetResponse;
import org.springframework.stereotype.Component;

@Component
public class AssetMapper {

    public Asset toEntity(AssetRequest request) {
        return Asset.builder()
            .code(request.getCode())
            .name(request.getName())
            .description(request.getDescription())
            .orgId(request.getOrgId())
            .build();
    }

    public AssetResponse toResponse(Asset asset) {
        return AssetResponse.builder()
            .id(asset.getId())
            .code(asset.getCode())
            .name(asset.getName())
            .description(asset.getDescription())
            .orgId(asset.getOrgId())
            .createdBy(asset.getCreatedBy() != null ? asset.getCreatedBy().getId() : null)
            .updatedBy(asset.getUpdatedBy() != null ? asset.getUpdatedBy().getId() : null)
            .createdAt(asset.getCreatedAt())
            .updatedAt(asset.getUpdatedAt())
            .build();
    }
}

