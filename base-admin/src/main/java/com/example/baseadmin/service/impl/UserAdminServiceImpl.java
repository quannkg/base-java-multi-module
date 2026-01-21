package com.example.baseadmin.service.impl;

import com.example.basemodel.dto.common.PageResponse;
import com.example.basemodel.dto.user.UserCreateRequest;
import com.example.basemodel.dto.user.UserDto;
import com.example.basemodel.dto.user.UserUpdateRequest;

public interface UserAdminServiceImpl {
    PageResponse<UserDto> list(Integer page, Integer size, String sort);
    UserDto create(UserCreateRequest request);
    UserDto update(Long id, UserUpdateRequest request);
    void delete(Long id);
}
