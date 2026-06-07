package com.posapp.controller;

import com.posapp.dao.CategoryDAO;
import com.posapp.model.Category;
import java.util.List;

/**
 * Controller for category management operations.
 */
public class CategoryController {

    private final CategoryDAO categoryDAO;

    public CategoryController(CategoryDAO categoryDAO) {
        this.categoryDAO = categoryDAO;
    }

    public List<Category> getAllCategories() {
        return categoryDAO.findAll();
    }

    public Category createCategory(String name, String description) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Category name is required");
        }

        Category category = new Category();
        category.setName(name.trim());
        category.setDescription(description != null ? description.trim() : null);
        return categoryDAO.save(category);
    }

    public void updateCategory(Category category) {
        if (category == null || category.getId() == null) {
            throw new IllegalArgumentException("Category must be specified");
        }
        if (category.getName() == null || category.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Category name is required");
        }

        category.setName(category.getName().trim());
        categoryDAO.update(category);
    }

    public void removeCategory(Integer categoryId) {
        if (categoryId == null) {
            throw new IllegalArgumentException("Category ID is required");
        }
        categoryDAO.delete(categoryId);
    }
}
