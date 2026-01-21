package com.example.baseadmin.service.impl;

import com.example.basemodel.dto.common.PageResponse;
import com.example.basemodel.dto.user.UserGroupDto;
import com.example.basemodel.dto.user.UserGroupRequest;

public interface UserGroupAdminServiceImpl {
    PageResponse<UserGroupDto> list(Integer page, Integer size, String sort);
    UserGroupDto save(UserGroupRequest request);
    void delete(Long id);
}
