package com.example.baseadmin.service;

import com.example.baseadmin.service.impl.MenuAdminServiceImpl;
import com.example.basemodel.domain.entity.Menu;
import com.example.basemodel.dto.user.MenuDto;
import com.example.basemodel.dto.user.MenuRequest;
import com.example.basemodel.exception.NotFoundException;
import com.example.basemodel.repository.MenuRepository;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MenuAdminService implements MenuAdminServiceImpl {

    private final MenuRepository menuRepository;

    public MenuAdminService(MenuRepository menuRepository) {
        this.menuRepository = menuRepository;
    }

    @Override
    public List<MenuDto> list() {
        return menuRepository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public MenuDto save(MenuRequest request) {
        Menu menu = request.getId() != null
            ? menuRepository.findById(request.getId()).orElseThrow(() -> new NotFoundException("Menu not found"))
            : new Menu();
        menu.setCode(request.getCode());
        menu.setName(request.getName());
        menu.setPath(request.getPath());
        menu.setIcon(request.getIcon());
        menu.setSortOrder(request.getSortOrder());
        return toDto(menuRepository.save(menu));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Menu menu = menuRepository.findById(id).orElseThrow(() -> new NotFoundException("Menu not found"));
        menuRepository.delete(menu);
    }

    private MenuDto toDto(Menu menu) {
        return MenuDto.builder()
            .code(menu.getCode())
            .name(menu.getName())
            .path(menu.getPath())
            .icon(menu.getIcon())
            .sortOrder(menu.getSortOrder())
            .build();
    }
}
