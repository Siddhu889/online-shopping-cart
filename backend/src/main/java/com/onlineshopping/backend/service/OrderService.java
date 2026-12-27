package com.onlineshopping.backend.service;

import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;

import com.onlineshopping.backend.entity.Order;
import com.onlineshopping.backend.repository.OrderRepository;

@Service
public class OrderService {

    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAllByOrderByOrderDateDescOrderIdDesc();
    }

    public boolean updateOrderStatus(int orderId, String newStatus) {
        if (orderId <= 0 || newStatus == null || newStatus.trim().isEmpty()) {
            return false;
        }

        newStatus = newStatus.trim().toLowerCase(Locale.ROOT);

        if (!newStatus.equals("pending") &&
                !newStatus.equals("confirmed") &&
                !newStatus.equals("shipped") &&
                !newStatus.equals("delivered") &&
                !newStatus.equals("cancelled")) {
            return false;
        }

        Order order = orderRepository.findById(orderId).orElse(null);

        if (order == null) {
            return false;
        }

        order.setOrderStatus(newStatus);
        orderRepository.save(order);
        return true;
    }
}