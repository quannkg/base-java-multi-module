package com.example.baseadmin.service;

import com.example.baseadmin.service.impl.UserAdminServiceImpl;
import com.example.basemodel.domain.entity.User;
import com.example.basemodel.dto.common.PageResponse;
import com.example.basemodel.dto.user.UserCreateRequest;
import com.example.basemodel.dto.user.UserDto;
import com.example.basemodel.dto.user.UserUpdateRequest;
import com.example.basemodel.exception.BusinessException;
import com.example.basemodel.exception.ErrorCode;
import com.example.basemodel.exception.NotFoundException;
import com.example.basemodel.repository.UserGroupRepository;
import com.example.basemodel.repository.UserRepository;
import com.example.basemodel.service.BaseService;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserAdminService extends BaseService implements UserAdminServiceImpl {

    private final UserRepository userRepository;
    private final UserGroupRepository userGroupRepository;
    private final PasswordEncoder passwordEncoder;

    public UserAdminService(UserRepository userRepository,
                            UserGroupRepository userGroupRepository,
                            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.userGroupRepository = userGroupRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public PageResponse<UserDto> list(Integer page, Integer size, String sort) {
        Pageable pageable = buildPageable(page, size, sort, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<User> pageResult = userRepository.findAll(pageable);
        return PageResponse.<UserDto>builder()
            .items(pageResult.map(this::toDto).getContent())
            .page(pageable.getPageNumber())
            .size(pageable.getPageSize())
            .totalElements(pageResult.getTotalElements())
            .totalPages(pageResult.getTotalPages())
            .build();
    }

    @Override
    @Transactional
    public UserDto create(UserCreateRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "Username already exists");
        }
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole());
        user.setOrgId(request.getOrgId());
        if (request.getGroupIds() != null) {
            user.setGroups(request.getGroupIds().stream()
                .map(id -> userGroupRepository.findById(id).orElseThrow(() -> new NotFoundException("Group not found")))
                .collect(Collectors.toSet()));
        }
        return toDto(userRepository.save(user));
    }

    @Override
    @Transactional
    public UserDto update(Long id, UserUpdateRequest request) {
        User user = userRepository.findById(id).orElseThrow(() -> new NotFoundException("User not found"));
        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        if (request.getRole() != null) {
            user.setRole(request.getRole());
        }
        user.setOrgId(request.getOrgId());
        if (request.getGroupIds() != null) {
            user.setGroups(request.getGroupIds().stream()
                .map(groupId -> userGroupRepository.findById(groupId).orElseThrow(() -> new NotFoundException("Group not found")))
                .collect(Collectors.toSet()));
        }
        return toDto(userRepository.save(user));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        User user = userRepository.findById(id).orElseThrow(() -> new NotFoundException("User not found"));
        userRepository.delete(user);
    }

    private UserDto toDto(User user) {
        Set<String> groups = user.getGroups().stream().map(g -> g.getCode()).collect(Collectors.toSet());
        return UserDto.builder()
            .id(user.getId())
            .username(user.getUsername())
            .fullName(user.getFullName())
            .role(user.getRole())
            .orgId(user.getOrgId())
            .groups(groups)
            .build();
    }
}
