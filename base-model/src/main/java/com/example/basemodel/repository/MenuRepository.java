package com.example.basemodel.repository;

import com.example.basemodel.domain.entity.Menu;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MenuRepository extends JpaRepository<Menu, Long> {
    Optional<Menu> findByCode(String code);
}

