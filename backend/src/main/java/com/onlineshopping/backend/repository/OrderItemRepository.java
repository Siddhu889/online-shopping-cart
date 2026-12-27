package com.onlineshopping.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.onlineshopping.backend.entity.OrderItem;

public interface OrderItemRepository extends JpaRepository<OrderItem, Integer> {

	List<OrderItem> findByOrder_OrderIdOrderByOrderItemIdAsc(
			Integer orderId);
	
}
