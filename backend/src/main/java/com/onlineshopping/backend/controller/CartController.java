package com.onlineshopping.backend.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.onlineshopping.backend.dto.AddToCartRequest;
import com.onlineshopping.backend.dto.CartItemResponse;
import com.onlineshopping.backend.dto.CartResponse;
import com.onlineshopping.backend.dto.MessageResponse;
import com.onlineshopping.backend.dto.UpdateCartItemRequest;

import com.onlineshopping.backend.entity.Cart;
import com.onlineshopping.backend.entity.CartItem;
import com.onlineshopping.backend.entity.Product;

import com.onlineshopping.backend.service.CartService;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    // Display the logged-in customer's cart.
    @GetMapping
    public ResponseEntity<?> getCart(HttpSession session) {

        Integer customerId = getCustomerId(session);

        if (customerId == null) {

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new MessageResponse(
                            false, "Please login first"));
        }

        Cart cart = cartService.getOrCreateCart(customerId);

        if (cart == null) {

            return ResponseEntity.badRequest()
                    .body(new MessageResponse(
                            false, "Unable to open cart"));
        }

        List<CartItem> cartItems =
                cartService.getCartItems(cart.getCartId());

        List<CartItemResponse> itemResponses = new ArrayList<>();

        int totalItems = 0;

        for (CartItem item : cartItems) {

            CartItemResponse response = new CartItemResponse();

            response.setCartItemId(item.getCartItemId());

            response.setProductId(
                    item.getProduct().getProductId());

            response.setProductName(
                    item.getProduct().getProductName());

            response.setProductImage(
                    item.getProduct().getProductImage());

            response.setQuantity(item.getQuantity());
            response.setUnitPrice(item.getUnitPrice());
            response.setSubtotal(item.getSubtotal());

            totalItems = totalItems + item.getQuantity();

            itemResponses.add(response);
        }

        CartResponse cartResponse = new CartResponse();

        cartResponse.setCartItems(itemResponses);
        cartResponse.setTotalItems(totalItems);

        cartResponse.setTotalAmount(
                cartService.getCartTotal(cart.getCartId()));

        return ResponseEntity.ok(cartResponse);
    }

    // Add a product to the cart.
    @PostMapping("/add")
    public ResponseEntity<MessageResponse> addToCart(
            @RequestBody AddToCartRequest request,
            HttpSession session) {

        Integer customerId = getCustomerId(session);

        if (customerId == null) {

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new MessageResponse(
                            false, "Please login first"));
        }

        if (request.getProductId() == null ||
                request.getProductId() <= 0 ||
                request.getQuantity() == null ||
                request.getQuantity() <= 0) {

            return ResponseEntity.badRequest()
                    .body(new MessageResponse(
                            false, "Invalid product or quantity"));
        }

        Cart cart = cartService.getOrCreateCart(customerId);

        if (cart == null) {

            return ResponseEntity.badRequest()
                    .body(new MessageResponse(
                            false, "Unable to open cart"));
        }

        Product product = new Product();

        product.setProductId(request.getProductId());

        CartItem cartItem = new CartItem();

        cartItem.setCart(cart);
        cartItem.setProduct(product);
        cartItem.setQuantity(request.getQuantity());

        boolean added = cartService.addToCart(cartItem);

        if (!added) {

            return ResponseEntity.badRequest()
                    .body(new MessageResponse(
                            false,
                            "Unable to add product. Check availability."));
        }

        return ResponseEntity.ok(
                new MessageResponse(
                        true, "Product added to cart successfully"));
    }

    // Update product quantity.
    @PutMapping("/{cartItemId}")
    public ResponseEntity<MessageResponse> updateCart(
            @PathVariable("cartItemId") int cartItemId,
            @RequestBody UpdateCartItemRequest request,
            HttpSession session) {

        Integer customerId = getCustomerId(session);

        if (customerId == null) {

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new MessageResponse(
                            false, "Please login first"));
        }

        if (cartItemId <= 0 ||
                request.getQuantity() == null ||
                request.getQuantity() <= 0) {

            return ResponseEntity.badRequest()
                    .body(new MessageResponse(
                            false, "Invalid cart item or quantity"));
        }

        Cart cart = cartService.getOrCreateCart(customerId);

        if (cart == null) {

            return ResponseEntity.badRequest()
                    .body(new MessageResponse(
                            false, "Unable to open cart"));
        }

        boolean updated = cartService.updateCart(
                cartItemId,
                cart.getCartId(),
                request.getQuantity());

        if (!updated) {

            return ResponseEntity.badRequest()
                    .body(new MessageResponse(
                            false, "Unable to update cart. Check stock."));
        }

        return ResponseEntity.ok(
                new MessageResponse(
                        true, "Cart updated successfully"));
    }

    // Remove a product from the cart.
    @DeleteMapping("/{cartItemId}")
    public ResponseEntity<MessageResponse> removeFromCart(
            @PathVariable("cartItemId") int cartItemId,
            HttpSession session) {

        Integer customerId = getCustomerId(session);

        if (customerId == null) {

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new MessageResponse(
                            false, "Please login first"));
        }

        Cart cart = cartService.getOrCreateCart(customerId);

        if (cart == null) {

            return ResponseEntity.badRequest()
                    .body(new MessageResponse(
                            false, "Unable to open cart"));
        }

        boolean removed = cartService.removeFromCart(
                cartItemId, cart.getCartId());

        if (!removed) {

            return ResponseEntity.badRequest()
                    .body(new MessageResponse(
                            false, "Unable to remove cart item"));
        }

        return ResponseEntity.ok(
                new MessageResponse(
                        true, "Product removed successfully"));
    }

    // Retrieve the logged-in customer's ID.
    private Integer getCustomerId(HttpSession session) {

        if (!Boolean.TRUE.equals(session.getAttribute("loggedIn"))
                || !"customer".equals(
                        session.getAttribute("loginType"))) {

            return null;
        }

        return (Integer) session.getAttribute("customerId");
    }
}