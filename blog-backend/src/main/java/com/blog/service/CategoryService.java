package com.blog.service;

import com.blog.dto.CategoryRequest;
import com.blog.entity.Category;

import java.util.List;

public interface CategoryService {

    Category createCategory(CategoryRequest request);

    Category updateCategory(String id, CategoryRequest request);

    void deleteCategory(String id);

    Category getCategoryById(String id);

    Category getCategoryBySlug(String slug);

    List<Category> getAllCategories();
}
