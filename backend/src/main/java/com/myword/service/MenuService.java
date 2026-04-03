package com.myword.service;

import com.myword.entity.Menu;

import java.util.List;

public interface MenuService {
    List<Menu> getAllMenus();
    Menu getMenuById(Long id);
    Menu createMenu(Menu menu);
    Menu updateMenu(Long id, Menu menu);
    void deleteMenu(Long id);
    List<Menu> getMenusByParentId(Long parentId);
}