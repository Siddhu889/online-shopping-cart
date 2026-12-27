package com.onlineshopping.backend.service;

import java.util.List;

import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import com.onlineshopping.backend.entity.Category;
import com.onlineshopping.backend.repository.CategoryRepository;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public String addCategory(Category category) {
        String error = validateCategory(category);

        if (error != null) {
            return error;
        }

        try {
            if (nameAlreadyUsed(category.getCategoryName(), null)) {
                return "This category name already exists";
            }

            category.setCategoryId(null);
            categoryRepository.save(category);
            return "Category added successfully";
        } catch (DataAccessException e) {
            return "Unable to add category. Please check the database connection.";
        }
    }

    public List<Category> getAllCategories() {
        return categoryRepository.findAllByOrderByCategoryIdAsc();
    }

    public Category getCategoryById(int id) {
        if (id <= 0) {
            return null;
        }

        return categoryRepository.findById(id).orElse(null);
    }

    public String updateCategory(Category category) {
        if (category == null || category.getCategoryId() == null ||
                category.getCategoryId() <= 0) {
            return "Invalid category ID";
        }

        String error = validateCategory(category);

        if (error != null) {
            return error;
        }

        try {
            Category existing = getCategoryById(category.getCategoryId());

            if (existing == null) {
                return "Category not found";
            }

            if (nameAlreadyUsed(category.getCategoryName(), existing.getCategoryId())) {
                return "This category name already exists";
            }

            existing.setCategoryName(category.getCategoryName());
            existing.setDescription(category.getDescription());
            categoryRepository.save(existing);

            return "Category updated successfully";
        } catch (DataAccessException e) {
            return "Unable to update category";
        }
    }

    public String deleteCategory(int id) {
        if (id <= 0) {
            return "Invalid category ID";
        }

        try {
            if (!categoryRepository.existsById(id)) {
                return "Category not found or could not be deleted";
            }

            categoryRepository.deleteById(id);
            return "Category deleted successfully";
        } catch (DataAccessException e) {
            return "Category not found or could not be deleted";
        }
    }

    private boolean nameAlreadyUsed(String name, Integer currentId) {
        for (Category existing : getAllCategories()) {
            // During an update, the category can keep its own name.
            if (!existing.getCategoryId().equals(currentId) &&
                    name.equalsIgnoreCase(existing.getCategoryName())) {
                return true;
            }
        }

        return false;
    }

    private String validateCategory(Category category) {
        if (category == null) {
            return "Invalid category data";
        }

        String name = category.getCategoryName();
        String description = category.getDescription();

        if (name == null || name.trim().isEmpty()) {
            return "Category name is required";
        }

        if (name.trim().length() > 100) {
            return "Category name cannot exceed 100 characters";
        }

        if (description == null || description.trim().isEmpty()) {
            return "Category description is required";
        }

        if (description.trim().length() > 500) {
            return "Category description cannot exceed 500 characters";
        }

        category.setCategoryName(name.trim());
        category.setDescription(description.trim());
        return null;
    }
}