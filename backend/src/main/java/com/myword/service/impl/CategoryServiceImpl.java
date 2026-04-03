package com.myword.service.impl;

import com.myword.entity.Category;
import com.myword.repository.CategoryRepository;
import com.myword.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.ArrayList;

@Service
public class CategoryServiceImpl implements CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    @Override
    public Category save(Category category) {
        return categoryRepository.save(category);
    }

    @Override
    public List<Category> findAll() {
        // 首先获取所有分类
        List<Category> allCategories = categoryRepository.findAll();
        // 然后构建树形结构
        return buildCategoryTree(allCategories);
    }
    
    private List<Category> buildCategoryTree(List<Category> allCategories) {
        // 首先获取所有根分类
        List<Category> rootCategories = categoryRepository.findByParentIsNull();
        // 为每个根分类添加子分类
        for (Category rootCategory : rootCategories) {
            addChildrenToCategory(rootCategory, allCategories);
        }
        return rootCategories;
    }
    
    private void addChildrenToCategory(Category parentCategory, List<Category> allCategories) {
        // 查找所有子分类
        List<Category> children = new ArrayList<>();
        for (Category category : allCategories) {
            if (category.getParent() != null && category.getParent().getId().equals(parentCategory.getId())) {
                children.add(category);
            }
        }
        // 为每个子分类添加其子分类
        for (Category child : children) {
            addChildrenToCategory(child, allCategories);
        }
        // 设置子分类列表
        parentCategory.setChildren(children);
    }

    @Override
    public List<Category> findRootCategories() {
        // 首先获取所有分类
        List<Category> allCategories = categoryRepository.findAll();
        // 然后构建树形结构
        return buildCategoryTree(allCategories);
    }

    @Override
    public Category findById(Long id) {
        return categoryRepository.findById(id).orElse(null);
    }

    @Override
    public void delete(Long id) {
        categoryRepository.deleteById(id);
    }
}
