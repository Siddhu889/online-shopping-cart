package com.onlineshopping.backend.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.onlineshopping.backend.dto.CategoryRequest;
import com.onlineshopping.backend.dto.CategoryResponse;
import com.onlineshopping.backend.dto.MessageResponse;

import com.onlineshopping.backend.entity.Category;

import com.onlineshopping.backend.service.CategoryService;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    // Get all categories.
    @GetMapping
    public ResponseEntity<List<CategoryResponse>> getAllCategories() {

        List<Category> categories =
                categoryService.getAllCategories();

        List<CategoryResponse> responses = new ArrayList<>();

        for (Category category : categories) {
            responses.add(convertToResponse(category));
        }

        return ResponseEntity.ok(responses);
    }

    // Get a particular category.
    @GetMapping("/{id}")
    public ResponseEntity<?> getCategoryById(
            @PathVariable("id") int id) {

        Category category = categoryService.getCategoryById(id);

        if (category == null) {

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new MessageResponse(
                            false, "Category not found"));
        }

        return ResponseEntity.ok(convertToResponse(category));
    }

    // Add a new category.
    @PostMapping
    public ResponseEntity<MessageResponse> addCategory(
            @RequestBody CategoryRequest categoryRequest,
            HttpSession session) {

        if (!isAdmin(session)) {

            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new MessageResponse(
                            false, "Admin access required"));
        }

        Category category = new Category();

        category.setCategoryName(categoryRequest.getCategoryName());
        category.setDescription(categoryRequest.getDescription());

        String result = categoryService.addCategory(category);

        if ("Category added successfully".equals(result)) {

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new MessageResponse(true, result));
        }

        return ResponseEntity.badRequest()
                .body(new MessageResponse(false, result));
    }

    // Update an existing category.
    @PutMapping("/{id}")
    public ResponseEntity<MessageResponse> updateCategory(
            @PathVariable("id") int id,
            @RequestBody CategoryRequest categoryRequest,
            HttpSession session) {

        if (!isAdmin(session)) {

            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new MessageResponse(
                            false, "Admin access required"));
        }

        Category category = new Category();

        category.setCategoryId(id);
        category.setCategoryName(categoryRequest.getCategoryName());
        category.setDescription(categoryRequest.getDescription());

        String result = categoryService.updateCategory(category);

        if ("Category updated successfully".equals(result)) {

            return ResponseEntity.ok(
                    new MessageResponse(true, result));
        }

        return ResponseEntity.badRequest()
                .body(new MessageResponse(false, result));
    }

    // Delete a category.
    @DeleteMapping("/{id}")
    public ResponseEntity<MessageResponse> deleteCategory(
            @PathVariable("id") int id,
            HttpSession session) {

        if (!isAdmin(session)) {

            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new MessageResponse(
                            false, "Admin access required"));
        }

        String result = categoryService.deleteCategory(id);

        if ("Category deleted successfully".equals(result)) {

            return ResponseEntity.ok(
                    new MessageResponse(true, result));
        }

        return ResponseEntity.badRequest()
                .body(new MessageResponse(false, result));
    }

    // Convert Category entity into response DTO.
    private CategoryResponse convertToResponse(Category category) {

        CategoryResponse response = new CategoryResponse();

        response.setCategoryId(category.getCategoryId());
        response.setCategoryName(category.getCategoryName());
        response.setDescription(category.getDescription());

        return response;
    }

    private boolean isAdmin(HttpSession session) {

        return Boolean.TRUE.equals(session.getAttribute("loggedIn"))
                && "admin".equals(session.getAttribute("loginType"));
    }
}