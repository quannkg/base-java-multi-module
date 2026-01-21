package com.example.baseadmin.service.impl;

import com.example.basemodel.dto.user.MenuDto;
import com.example.basemodel.dto.user.MenuRequest;
import java.util.List;

public interface MenuAdminServiceImpl {
    List<MenuDto> list();
    MenuDto save(MenuRequest request);
    void delete(Long id);
}
