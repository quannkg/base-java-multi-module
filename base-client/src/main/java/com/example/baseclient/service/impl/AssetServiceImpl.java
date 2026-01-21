package com.example.baseclient.service.impl;

import com.example.basemodel.dto.asset.AssetRequest;
import com.example.basemodel.dto.asset.AssetResponse;
import com.example.basemodel.dto.common.PageResponse;

public interface AssetServiceImpl {
    PageResponse<AssetResponse> search(String keyword, Integer page, Integer size, String sort);
    AssetResponse get(Long id);
    AssetResponse create(AssetRequest request);
    AssetResponse update(Long id, AssetRequest request);
    void delete(Long id);
}
