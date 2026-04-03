package com.myword.service.impl;

import com.myword.entity.Menu;
import com.myword.repository.MenuRepository;
import com.myword.service.MenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MenuServiceImpl implements MenuService {

    @Autowired
    private MenuRepository menuRepository;

    @Override
    public List<Menu> getAllMenus() {
        return menuRepository.findAllByOrderByOrderIndexAsc();
    }

    @Override
    public Menu getMenuById(Long id) {
        return menuRepository.findById(id).orElse(null);
    }

    @Override
    public Menu createMenu(Menu menu) {
        return menuRepository.save(menu);
    }

    @Override
    public Menu updateMenu(Long id, Menu menu) {
        Menu existingMenu = menuRepository.findById(id).orElse(null);
        if (existingMenu != null) {
            existingMenu.setName(menu.getName());
            existingMenu.setPath(menu.getPath());
            existingMenu.setIcon(menu.getIcon());
            existingMenu.setOrderIndex(menu.getOrderIndex());
            existingMenu.setRequireAdmin(menu.isRequireAdmin());
            existingMenu.setParentId(menu.getParentId());
            return menuRepository.save(existingMenu);
        }
        return null;
    }

    @Override
    public void deleteMenu(Long id) {
        menuRepository.deleteById(id);
    }

    @Override
    public List<Menu> getMenusByParentId(Long parentId) {
        return menuRepository.findByParentId(parentId);
    }
}