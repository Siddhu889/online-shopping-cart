package com.onlineshopping.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.repository.Repository;

import com.onlineshopping.backend.entity.Order;

public interface OrderHistoryRepository
        extends Repository<Order, Integer> {

    @EntityGraph(attributePaths = {
            "orderItems",
            "orderItems.product"
    })
    List<Order> findByCustomer_CustomerIDOrderByOrderDateDescOrderIdDesc(
            Integer customerId);

}