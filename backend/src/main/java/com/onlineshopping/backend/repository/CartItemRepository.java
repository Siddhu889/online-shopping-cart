package com.onlineshopping.backend.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.onlineshopping.backend.entity.CartItem;

public interface CartItemRepository extends JpaRepository<CartItem, Integer> {

    Optional<CartItem> findByCartItemIdAndCart_CartId(
            Integer cartItemId, Integer cartId);

    List<CartItem> findByCart_CartId(Integer cartId);

    @Query("SELECT COALESCE(SUM(c.subtotal), 0) " +
           "FROM CartItem c WHERE c.cart.cartId = :cartId")
    BigDecimal getCartTotal(@Param("cartId") Integer cartId);
}