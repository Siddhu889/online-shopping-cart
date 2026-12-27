package com.onlineshopping.backend.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import com.onlineshopping.backend.entity.Category;
import com.onlineshopping.backend.entity.Product;
import com.onlineshopping.backend.repository.ProductRepository;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryService categoryService;

    public ProductService(ProductRepository productRepository,
                          CategoryService categoryService) {
        this.productRepository = productRepository;
        this.categoryService = categoryService;
    }

    public void addProduct(Product product) {
        validateProduct(product);

        if (product.getProductImage() == null ||
                product.getProductImage().trim().isEmpty()) {
            throw new IllegalArgumentException("Product image is required");
        }

        product.setProductId(null);
        product.setAvailability(
                product.getStockQuantity() > 0 ? "In Stock" : "Out of Stock");

        productRepository.save(product);
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Product getProductById(int id) {
        if (id <= 0) {
            return null;
        }

        return productRepository.findById(id).orElse(null);
    }

    public List<Product> getProductsByCategory(int categoryId) {
        if (categoryId <= 0) {
            throw new IllegalArgumentException("Invalid category ID");
        }

        Category category = categoryService.getCategoryById(categoryId);

        if (category == null) {
            return new ArrayList<>();
        }

        return productRepository.findByCategory(category);
    }

    public List<Product> getLowStockProducts(int threshold) {
        return productRepository
                .findByStockQuantityLessThanOrderByStockQuantityAsc(threshold);
    }

    public boolean updateProduct(Product product) {
        if (product == null || product.getProductId() == null ||
                product.getProductId() <= 0) {
            throw new IllegalArgumentException("Invalid product ID");
        }

        validateProduct(product);

        Product existingProduct = getProductById(product.getProductId());

        if (existingProduct == null) {
            return false;
        }

        existingProduct.setProductName(product.getProductName());
        existingProduct.setPrice(product.getPrice());
        existingProduct.setStockQuantity(product.getStockQuantity());
        existingProduct.setCategory(product.getCategory());
        existingProduct.setProductDescription(product.getProductDescription());
        existingProduct.setProductDetails(product.getProductDetails());
        existingProduct.setProductFeatures(product.getProductFeatures());

        // Keep the current image when the admin leaves the image field blank.
        if (product.getProductImage() != null &&
                !product.getProductImage().isBlank()) {
            existingProduct.setProductImage(product.getProductImage());
        }

        existingProduct.setAvailability(
                product.getStockQuantity() > 0 ? "In Stock" : "Out of Stock");

        try {
            productRepository.save(existingProduct);
            return true;
        } catch (DataAccessException e) {
            return false;
        }
    }

    public boolean deleteProduct(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid product ID");
        }

        if (!productRepository.existsById(id)) {
            return false;
        }

        try {
            productRepository.deleteById(id);
            return true;
        } catch (DataAccessException e) {
            return false;
        }
    }

    public List<Product> searchProductsByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return getAllProducts();
        }

        String searchText = name.trim().toLowerCase();
        List<Product> matchingProducts = new ArrayList<>();

        for (Product product : getAllProducts()) {
            if (product.getProductName() != null &&
                    product.getProductName().toLowerCase().contains(searchText)) {
                matchingProducts.add(product);
            }
        }

        return matchingProducts;
    }

    private void validateProduct(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("Invalid product data");
        }

        String name = product.getProductName();
        BigDecimal price = product.getPrice();
        Integer quantity = product.getStockQuantity();

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Product name is required");
        }

        if (name.trim().length() > 100) {
            throw new IllegalArgumentException(
                    "Product name cannot exceed 100 characters");
        }

        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Product price must be greater than zero");
        }

        if (quantity == null || quantity < 0) {
            throw new IllegalArgumentException(
                    "Stock quantity cannot be null or negative");
        }

        if (product.getCategory() == null ||
                product.getCategory().getCategoryId() == null ||
                product.getCategory().getCategoryId() <= 0) {
            throw new IllegalArgumentException("Please select a valid category");
        }

        Category category = categoryService.getCategoryById(
                product.getCategory().getCategoryId());

        if (category == null) {
            throw new IllegalArgumentException("Please select a valid category");
        }

        if (product.getProductDescription() != null &&
                product.getProductDescription().length() > 500) {
            throw new IllegalArgumentException(
                    "Description cannot exceed 500 characters");
        }

        if (product.getProductDetails() != null &&
                product.getProductDetails().length() > 1000) {
            throw new IllegalArgumentException(
                    "Product details cannot exceed 1000 characters");
        }

        product.setProductName(name.trim());
        product.setCategory(category);
    }
}