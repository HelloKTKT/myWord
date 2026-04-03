package com.myword.service;

import com.myword.entity.Category;
import java.util.List;

public interface CategoryService {
    Category save(Category category);
    List<Category> findAll();
    List<Category> findRootCategories();
    Category findById(Long id);
    void delete(Long id);
}
