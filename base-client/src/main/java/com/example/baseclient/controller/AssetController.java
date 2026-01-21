package com.example.baseclient.controller;

import com.example.baseclient.service.impl.AssetServiceImpl;
import com.example.basemodel.constants.PermissionCodes;
import com.example.basemodel.dto.asset.AssetRequest;
import com.example.basemodel.dto.asset.AssetResponse;
import com.example.basemodel.dto.common.ApiResponse;
import com.example.basemodel.dto.common.PageResponse;
import com.example.basesecurity.annotation.RequirePermission;
import com.example.basesecurity.context.TraceIdHolder;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/assets")
@Tag(name = "Assets")
public class AssetController {

    private final AssetServiceImpl assetService;

    public AssetController(AssetServiceImpl assetService) {
        this.assetService = assetService;
    }

    @GetMapping
    @RequirePermission(PermissionCodes.ASSET_READ)
    @Operation(summary = "List assets with data permission enforcement")
    public ApiResponse<PageResponse<AssetResponse>> search(@RequestParam(name = "keyword", required = false) String keyword,
                                                           @RequestParam(name = "page", defaultValue = "0") Integer page,
                                                           @RequestParam(name = "size", defaultValue = "20") Integer size,
                                                           @RequestParam(name = "sort", required = false) String sort) {
        return ApiResponse.success(assetService.search(keyword, page, size, sort), TraceIdHolder.getTraceId());
    }

    @GetMapping("/{id}")
    @RequirePermission(PermissionCodes.ASSET_READ)
    public ApiResponse<AssetResponse> detail(@PathVariable Long id) {
        return ApiResponse.success(assetService.get(id), TraceIdHolder.getTraceId());
    }

    @PostMapping
    @RequirePermission(PermissionCodes.ASSET_WRITE)
    public ApiResponse<AssetResponse> create(@Valid @RequestBody AssetRequest request) {
        return ApiResponse.success(assetService.create(request), TraceIdHolder.getTraceId());
    }

    @PutMapping("/{id}")
    @RequirePermission(PermissionCodes.ASSET_WRITE)
    public ApiResponse<AssetResponse> update(@PathVariable Long id, @Valid @RequestBody AssetRequest request) {
        return ApiResponse.success(assetService.update(id, request), TraceIdHolder.getTraceId());
    }

    @DeleteMapping("/{id}")
    @RequirePermission(PermissionCodes.ASSET_WRITE)
    public ApiResponse<Void> delete(@PathVariable Long id) {
        assetService.delete(id);
        return ApiResponse.success(TraceIdHolder.getTraceId());
    }
}
