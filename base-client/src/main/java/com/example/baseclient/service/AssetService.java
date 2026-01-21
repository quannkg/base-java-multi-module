package com.example.baseclient.service;

import com.example.baseclient.mapper.AssetMapper;
import com.example.baseclient.service.impl.AssetServiceImpl;
import com.example.baseclient.service.impl.DataScopeServiceImpl;
import com.example.baseclient.specification.AssetSpecifications;
import com.example.basemodel.domain.entity.Asset;
import com.example.basemodel.domain.entity.User;
import com.example.basemodel.dto.asset.AssetRequest;
import com.example.basemodel.dto.asset.AssetResponse;
import com.example.basemodel.dto.common.PageResponse;
import com.example.basemodel.exception.BusinessException;
import com.example.basemodel.exception.ErrorCode;
import com.example.basemodel.exception.NotFoundException;
import com.example.basemodel.repository.AssetRepository;
import com.example.basemodel.repository.UserRepository;
import com.example.basemodel.service.BaseService;
import com.example.basesecurity.context.UserPrincipal;
import com.example.basesecurity.util.SecurityUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AssetService extends BaseService implements AssetServiceImpl {

    private final AssetRepository assetRepository;
    private final UserRepository userRepository;
    private final DataScopeServiceImpl dataScopeService;
    private final AssetSpecifications assetSpecifications;
    private final AssetMapper assetMapper;

    public AssetService(AssetRepository assetRepository,
                        UserRepository userRepository,
                        DataScopeServiceImpl dataScopeService,
                        AssetSpecifications assetSpecifications,
                        AssetMapper assetMapper) {
        this.assetRepository = assetRepository;
        this.userRepository = userRepository;
        this.dataScopeService = dataScopeService;
        this.assetSpecifications = assetSpecifications;
        this.assetMapper = assetMapper;
    }

    @Override
    public PageResponse<AssetResponse> search(String keyword, Integer page, Integer size, String sort) {
        UserPrincipal current = requireCurrentUser();
        DataScopeResult scope = dataScopeService.resolve(current.getUserId());
        Pageable pageable = buildPageable(page, size, sort, Sort.by(Sort.Direction.DESC, "createdAt"));
        Specification<Asset> specification = assetSpecifications.withFilters(keyword, scope);
        Page<Asset> data = assetRepository.findAll(specification, pageable);
        return PageResponse.<AssetResponse>builder()
            .items(data.map(assetMapper::toResponse).getContent())
            .totalElements(data.getTotalElements())
            .totalPages(data.getTotalPages())
            .page(pageable.getPageNumber())
            .size(pageable.getPageSize())
            .build();
    }

    @Override
    public AssetResponse get(Long id) {
        Asset asset = assetRepository.findById(id).orElseThrow(() -> new NotFoundException("Asset not found"));
        ensureAccess(asset);
        return assetMapper.toResponse(asset);
    }

    @Override
    @Transactional
    public AssetResponse create(AssetRequest request) {
        UserPrincipal current = requireCurrentUser();
        Asset asset = assetMapper.toEntity(request);
        User user = userRepository.findById(current.getUserId()).orElseThrow(() -> new NotFoundException("User not found"));
        asset.setCreatedBy(user);
        asset.setUpdatedBy(user);
        Asset saved = assetRepository.save(asset);
        return assetMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public AssetResponse update(Long id, AssetRequest request) {
        Asset asset = assetRepository.findById(id).orElseThrow(() -> new NotFoundException("Asset not found"));
        ensureAccess(asset);
        asset.setName(request.getName());
        asset.setDescription(request.getDescription());
        asset.setOrgId(request.getOrgId());
        User user = userRepository.findById(requireCurrentUser().getUserId())
            .orElseThrow(() -> new NotFoundException("User not found"));
        asset.setUpdatedBy(user);
        return assetMapper.toResponse(assetRepository.save(asset));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Asset asset = assetRepository.findById(id).orElseThrow(() -> new NotFoundException("Asset not found"));
        ensureAccess(asset);
        assetRepository.delete(asset);
    }

    private void ensureAccess(Asset asset) {
        UserPrincipal current = requireCurrentUser();
        DataScopeResult scope = dataScopeService.resolve(current.getUserId());
        switch (scope.scope()) {
            case ALL -> {
                return;
            }
            case ORG -> {
                if (!asset.getOrgId().equals(scope.user().getOrgId())) {
                    throw new BusinessException(ErrorCode.FORBIDDEN, "Asset out of organization scope");
                }
            }
            case CUSTOM -> {
                if (!scope.customOrgIds().contains(asset.getOrgId())) {
                    throw new BusinessException(ErrorCode.FORBIDDEN, "Asset out of custom scope");
                }
            }
            case SELF -> {
                if (asset.getCreatedBy() == null || !asset.getCreatedBy().getId().equals(scope.user().getId())) {
                    throw new BusinessException(ErrorCode.FORBIDDEN, "Asset out of self scope");
                }
            }
        }
    }

    private UserPrincipal requireCurrentUser() {
        UserPrincipal current = SecurityUtils.getCurrentUser();
        if (current == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "Unauthenticated");
        }
        return current;
    }
}
