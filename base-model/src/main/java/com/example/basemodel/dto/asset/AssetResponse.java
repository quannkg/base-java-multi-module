package com.example.basemodel.dto.asset;

import java.time.Instant;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AssetResponse {
    private final Long id;
    private final String code;
    private final String name;
    private final String description;
    private final Long orgId;
    private final Long createdBy;
    private final Long updatedBy;
    private final Instant createdAt;
    private final Instant updatedAt;
}

