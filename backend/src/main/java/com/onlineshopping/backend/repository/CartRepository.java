package com.onlineshopping.backend.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.onlineshopping.backend.entity.Cart;
import com.onlineshopping.backend.entity.Customer;

public interface CartRepository extends JpaRepository<Cart, Integer> {

	Optional<Cart> findByCustomerAndCartStatus(
			Customer customer, String cartStatus);
	
}
