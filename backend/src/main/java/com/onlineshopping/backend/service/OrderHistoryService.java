package com.onlineshopping.backend.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.onlineshopping.backend.dto.OrderHistoryResponse;
import com.onlineshopping.backend.dto.OrderItemResponse;

import com.onlineshopping.backend.entity.Order;
import com.onlineshopping.backend.entity.OrderItem;
import com.onlineshopping.backend.entity.Product;

import com.onlineshopping.backend.repository.OrderHistoryRepository;

@Service
public class OrderHistoryService {

    private final OrderHistoryRepository repository;

    public OrderHistoryService(OrderHistoryRepository repository) {

        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<OrderHistoryResponse> getHistory(Integer customerId) {

        // 1. Create an empty list for order history.

        List<OrderHistoryResponse> history = new ArrayList<>();

        // 2. Retrieve orders belonging to this customer.

        List<Order> orders = repository
                .findByCustomer_CustomerIDOrderByOrderDateDescOrderIdDesc(
                        customerId);

        // 3. Read each order.

        for (Order order : orders) {

            List<OrderItemResponse> items = new ArrayList<>();

            // 4. Read products purchased in each order.

            for (OrderItem item : order.getOrderItems()) {

                Product product = item.getProduct();

                OrderItemResponse row = new OrderItemResponse();

                if (product != null) {

                    row.setProductId(product.getProductId());

                    row.setProductName(product.getProductName());

                    row.setProductImage(product.getProductImage());
                }

                row.setQuantity(item.getQuantity());

                row.setUnitPrice(item.getUnitPrice());

                row.setSubtotal(item.getSubtotal());

                items.add(row);
            }

            // 5. Retrieve the payment method.

            String method = order.getPayments().isEmpty()
                    ? null
                    : order.getPayments().get(0).getPaymentMethod();

            // 6. Prepare the order history response.

            OrderHistoryResponse response =
                    new OrderHistoryResponse(

                            order.getOrderId(),

                            order.getOrderDate(),

                            order.getTotalAmount(),

                            order.getOrderStatus(),

                            method,

                            order.getPaymentStatus(),

                            items
                    );

            history.add(response);
        }

        // 7. Return all previous orders.

        return history;
    }
}