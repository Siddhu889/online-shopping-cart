package com.onlineshopping.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.onlineshopping.backend.entity.Customer;
import com.onlineshopping.backend.entity.Order;

public interface OrderRepository extends JpaRepository<Order, Integer>{

	List<Order> findAllByOrderByOrderDateDescOrderIdDesc();
	
	Optional<Order> findByOrderIdAndCustomer(
			Integer orderId, Customer customer);
	
}
