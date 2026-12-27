package com.onlineshopping.backend.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.onlineshopping.backend.dto.MessageResponse;
import com.onlineshopping.backend.dto.ProductRequest;
import com.onlineshopping.backend.dto.ProductResponse;

import com.onlineshopping.backend.entity.Category;
import com.onlineshopping.backend.entity.Product;

import com.onlineshopping.backend.service.ProductService;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // Get all products or search products by name.
    @GetMapping
    public ResponseEntity<List<ProductResponse>> getAllProducts(
            @RequestParam(value = "search", required = false)
            String search) {

        List<Product> products;

        if (search == null || search.trim().isEmpty()) {
            products = productService.getAllProducts();
        } else {
            products = productService.searchProductsByName(search);
        }

        List<ProductResponse> responses = new ArrayList<>();

        for (Product product : products) {
            responses.add(convertToResponse(product));
        }

        return ResponseEntity.ok(responses);
    }

    // Get a particular product.
    @GetMapping("/{id}")
    public ResponseEntity<?> getProductById(
            @PathVariable("id") int id) {

        Product product = productService.getProductById(id);

        if (product == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new MessageResponse(
                            false, "Product not found"));
        }

        return ResponseEntity.ok(convertToResponse(product));
    }

    // Get products according to category.
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<?> getProductsByCategory(
            @PathVariable("categoryId") int categoryId) {

        if (categoryId <= 0) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse(
                            false, "Invalid category ID"));
        }

        List<Product> products =
                productService.getProductsByCategory(categoryId);

        List<ProductResponse> responses = new ArrayList<>();

        for (Product product : products) {
            responses.add(convertToResponse(product));
        }

        return ResponseEntity.ok(responses);
    }

    // Add a new product.
    @PostMapping
    public ResponseEntity<MessageResponse> addProduct(
            @RequestBody ProductRequest productRequest,
            HttpSession session) {

        if (!isAdmin(session)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new MessageResponse(
                            false, "Admin access required"));
        }

        try {
            Product product = convertToEntity(productRequest);

            productService.addProduct(product);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new MessageResponse(
                            true, "Product added successfully"));

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest()
                    .body(new MessageResponse(
                            false, e.getMessage()));
        }
    }

    // Update an existing product.
    @PutMapping("/{id}")
    public ResponseEntity<MessageResponse> updateProduct(
            @PathVariable("id") int id,
            @RequestBody ProductRequest productRequest,
            HttpSession session) {

        if (!isAdmin(session)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new MessageResponse(
                            false, "Admin access required"));
        }

        try {
            Product product = convertToEntity(productRequest);

            product.setProductId(id);

            boolean updated = productService.updateProduct(product);

            if (!updated) {
                return ResponseEntity.badRequest()
                        .body(new MessageResponse(
                                false, "Unable to update product"));
            }

            return ResponseEntity.ok(
                    new MessageResponse(
                            true, "Product updated successfully"));

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest()
                    .body(new MessageResponse(
                            false, e.getMessage()));
        }
    }

    // Delete a product.
    @DeleteMapping("/{id}")
    public ResponseEntity<MessageResponse> deleteProduct(
            @PathVariable("id") int id,
            HttpSession session) {

        if (!isAdmin(session)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new MessageResponse(
                            false, "Admin access required"));
        }

        try {
            boolean deleted = productService.deleteProduct(id);

            if (!deleted) {
                return ResponseEntity.badRequest()
                        .body(new MessageResponse(
                                false, "Unable to delete product"));
            }

            return ResponseEntity.ok(
                    new MessageResponse(
                            true, "Product deleted successfully"));

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest()
                    .body(new MessageResponse(
                            false, e.getMessage()));
        }
    }

    // Convert request DTO into Product entity.
    private Product convertToEntity(ProductRequest request) {

        Product product = new Product();

        product.setProductName(request.getProductName());
        product.setPrice(request.getPrice());
        product.setStockQuantity(request.getStockQuantity());
        product.setProductImage(request.getProductImage());
        product.setProductDescription(request.getProductDescription());
        product.setProductDetails(request.getProductDetails());
        product.setProductFeatures(request.getProductFeatures());

        Category category = new Category();

        category.setCategoryId(request.getCategoryId());

        product.setCategory(category);

        return product;
    }

    // Convert Product entity into response DTO.
    static ProductResponse convertToResponse(Product product) {

        ProductResponse response = new ProductResponse();

        response.setProductId(product.getProductId());
        response.setProductName(product.getProductName());
        response.setPrice(product.getPrice());
        response.setStockQuantity(product.getStockQuantity());
        response.setAvailability(product.getAvailability());
        response.setProductImage(product.getProductImage());
        response.setProductDescription(product.getProductDescription());
        response.setProductDetails(product.getProductDetails());
        response.setProductFeatures(product.getProductFeatures());

        if (product.getCategory() != null) {

            response.setCategoryId(
                    product.getCategory().getCategoryId());

            response.setCategoryName(
                    product.getCategory().getCategoryName());
        }

        return response;
    }

    // Check whether the logged-in user is an admin.
    private boolean isAdmin(HttpSession session) {

        return Boolean.TRUE.equals(session.getAttribute("loggedIn"))
                && "admin".equals(session.getAttribute("loginType"));
    }
}