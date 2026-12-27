package com.onlineshopping.backend.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.onlineshopping.backend.entity.Cart;
import com.onlineshopping.backend.entity.CartItem;
import com.onlineshopping.backend.entity.Customer;
import com.onlineshopping.backend.entity.Product;
import com.onlineshopping.backend.repository.CartItemRepository;
import com.onlineshopping.backend.repository.CartRepository;
import com.onlineshopping.backend.repository.CustomerRepository;
import com.onlineshopping.backend.repository.ProductRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;

@Service
public class CartService {
	
	@PersistenceContext
	private EntityManager entityManager;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;

    public CartService(CartRepository cartRepository,
                       CartItemRepository cartItemRepository,
                       CustomerRepository customerRepository,
                       ProductRepository productRepository) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public Cart getOrCreateCart(int customerId) {
        if (customerId <= 0) {
            return null;
        }

        Customer customer = entityManager.find(
                Customer.class,
                customerId,
                LockModeType.PESSIMISTIC_WRITE);

        if (customer == null) {
            return null;
        }

        Cart existingCart = cartRepository
                .findByCustomerAndCartStatus(customer, "Active")
                .orElse(null);

        if (existingCart != null) {
            return existingCart;
        }

        Cart cart = new Cart();
        cart.setCustomer(customer);
        cart.setCartStatus("Active");
        cart.setCreatedAt(LocalDateTime.now());
        cart.setUpdatedAt(LocalDateTime.now());

        return cartRepository.save(cart);
    }

    @Transactional
    public boolean addToCart(CartItem cartItem) {
        if (cartItem == null || cartItem.getCart() == null ||
                cartItem.getProduct() == null || cartItem.getQuantity() == null ||
                cartItem.getQuantity() <= 0) {
            return false;
        }

        Integer cartId = cartItem.getCart().getCartId();
        Integer productId = cartItem.getProduct().getProductId();

        if (cartId == null || cartId <= 0 || productId == null || productId <= 0) {
            return false;
        }

        Cart cart = entityManager.find(
                Cart.class,
                cartId,
                LockModeType.PESSIMISTIC_WRITE);
        Product product = productRepository.findById(productId).orElse(null);

        if (cart == null || product == null) {
            return false;
        }

        CartItem existingItem = null;

        for (CartItem item : cartItemRepository.findByCart_CartId(cartId)) {
            if (productId.equals(item.getProduct().getProductId())) {
                existingItem = item;
                break;
            }
        }

        // If this product is already in the cart, check the combined quantity.
        long requestedQuantity = cartItem.getQuantity();

        if (existingItem != null) {
            requestedQuantity += existingItem.getQuantity();
        }

        if (product.getStockQuantity() == null ||
                requestedQuantity > product.getStockQuantity()) {
            return false;
        }

        int quantity = (int) requestedQuantity;
        BigDecimal price = product.getPrice();
        BigDecimal subtotal = price.multiply(BigDecimal.valueOf(quantity));

        if (existingItem != null) {
            existingItem.setQuantity(quantity);
            existingItem.setUnitPrice(price);
            existingItem.setSubtotal(subtotal);
            cartItemRepository.save(existingItem);
        } else {
            cartItem.setCartItemId(null);
            cartItem.setCart(cart);
            cartItem.setProduct(product);
            cartItem.setQuantity(quantity);
            cartItem.setUnitPrice(price);
            cartItem.setSubtotal(subtotal);
            cartItemRepository.save(cartItem);
        }

        cart.setUpdatedAt(LocalDateTime.now());
        return true;
    }

    public List<CartItem> getCartItems(int cartId) {
        if (cartId <= 0) {
            return new ArrayList<>();
        }

        return cartItemRepository.findByCart_CartId(cartId);
    }

    @Transactional
    public boolean updateCart(int itemId, int cartId, int quantity) {

        if (itemId <= 0 || cartId <= 0 || quantity <= 0) {
            return false;
        }

        Cart cart = entityManager.find(
                Cart.class,
                cartId,
                LockModeType.PESSIMISTIC_WRITE);

        if (cart == null) {
            return false;
        }

        CartItem item = cartItemRepository
                .findByCartItemIdAndCart_CartId(itemId, cartId)
                .orElse(null);

        if (item == null) {
            return false;
        }

        Integer stock = item.getProduct().getStockQuantity();

        if (stock == null || quantity > stock) {
            return false;
        }

        item.setQuantity(quantity);

        BigDecimal subtotal = item.getUnitPrice()
                .multiply(BigDecimal.valueOf(quantity));

        item.setSubtotal(subtotal);

        cartItemRepository.save(item);

        cart.setUpdatedAt(LocalDateTime.now());

        return true;
    }
    
    @Transactional
    public boolean removeFromCart(int itemId, int cartId) {

        if (itemId <= 0 || cartId <= 0) {
            return false;
        }

        Cart cart = entityManager.find(
                Cart.class,
                cartId,
                LockModeType.PESSIMISTIC_WRITE);

        if (cart == null) {
            return false;
        }

        CartItem item = cartItemRepository
                .findByCartItemIdAndCart_CartId(itemId, cartId)
                .orElse(null);

        if (item == null) {
            return false;
        }

        cartItemRepository.delete(item);

        cart.setUpdatedAt(LocalDateTime.now());

        return true;
    }

    public BigDecimal getCartTotal(int cartId) {
        if (cartId <= 0) {
            return BigDecimal.ZERO;
        }

        return cartItemRepository.getCartTotal(cartId);
    }
}