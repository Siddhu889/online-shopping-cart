package com.onlineshopping.backend.controller;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import com.onlineshopping.backend.dto.AdminOrderResponse;
import com.onlineshopping.backend.dto.MessageResponse;
import com.onlineshopping.backend.dto.OrderConfirmationResponse;
import com.onlineshopping.backend.dto.OrderItemResponse;
import com.onlineshopping.backend.dto.ShippingAddressResponse;
import com.onlineshopping.backend.dto.UpdateOrderStatusRequest;

import com.onlineshopping.backend.entity.Customer;
import com.onlineshopping.backend.entity.Order;
import com.onlineshopping.backend.entity.OrderItem;
import com.onlineshopping.backend.entity.Payment;
import com.onlineshopping.backend.entity.ShippingAddress;

import com.onlineshopping.backend.repository.CustomerRepository;
import com.onlineshopping.backend.repository.OrderItemRepository;
import com.onlineshopping.backend.repository.OrderRepository;

import com.onlineshopping.backend.service.OrderService;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    private final OrderRepository orderRepository;

    private final OrderItemRepository orderItemRepository;

    private final CustomerRepository customerRepository;

    public OrderController(OrderService orderService,
                           OrderRepository orderRepository,
                           OrderItemRepository orderItemRepository,
                           CustomerRepository customerRepository) {

        this.orderService = orderService;
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.customerRepository = customerRepository;
    }

    // Admin can display all orders.
    @GetMapping
    public ResponseEntity<?> getAllOrders(HttpSession session) {

        if (!isAdmin(session)) {

            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new MessageResponse(
                            false, "Admin access required"));
        }

        List<Order> orders = orderService.getAllOrders();

        List<AdminOrderResponse> responses = new ArrayList<>();

        for (Order order : orders) {

            responses.add(convertToResponse(order));
        }

        return ResponseEntity.ok(responses);
    }

    // Admin can update order status.
    @PutMapping("/{orderId}/status")
    public ResponseEntity<MessageResponse> updateOrderStatus(
            @PathVariable("orderId") int orderId,
            @RequestBody UpdateOrderStatusRequest request,
            HttpSession session) {

        if (!isAdmin(session)) {

            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new MessageResponse(
                            false, "Admin access required"));
        }

        boolean updated = orderService.updateOrderStatus(
                orderId, request.getOrderStatus());

        if (!updated) {

            return ResponseEntity.badRequest()
                    .body(new MessageResponse(
                            false, "Invalid order ID or order status"));
        }

        return ResponseEntity.ok(
                new MessageResponse(
                        true, "Order status updated successfully"));
    }

    // Display order confirmation for the logged-in customer.
    @GetMapping("/{orderId}/confirmation")
    @Transactional(readOnly = true)
    public ResponseEntity<?> getOrderConfirmation(
            @PathVariable("orderId") int orderId,
            HttpSession session) {

        if (!Boolean.TRUE.equals(session.getAttribute("loggedIn"))
                || !"customer".equals(
                        session.getAttribute("loginType"))) {

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new MessageResponse(
                            false, "Please login first"));
        }

        Integer customerId =
                (Integer) session.getAttribute("customerId");

        if (customerId == null || customerId <= 0) {

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new MessageResponse(
                            false, "Invalid customer session"));
        }

        Customer customer = customerRepository
                .findById(customerId)
                .orElse(null);

        if (customer == null) {

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new MessageResponse(
                            false, "Customer not found"));
        }

        // Find an order belonging to this customer.
        Order order = orderRepository
                .findByOrderIdAndCustomer(orderId, customer)
                .orElse(null);

        if (order == null) {

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new MessageResponse(
                            false, "Order not found"));
        }

        OrderConfirmationResponse response =
                new OrderConfirmationResponse();

        response.setOrderId(order.getOrderId());

        response.setOrderDate(order.getOrderDate());

        response.setTotalAmount(order.getTotalAmount());

        response.setOrderStatus(order.getOrderStatus());

        response.setPaymentStatus(order.getPaymentStatus());

        // Get payment method from the saved payment record.
        List<Payment> payments = order.getPayments();

        if (payments != null && !payments.isEmpty()) {

            Payment payment = payments.get(0);

            response.setPaymentMethod(payment.getPaymentMethod());
        }

        // Prepare shipping address details.
        ShippingAddress address = order.getShippingAddress();

        if (address != null) {

            ShippingAddressResponse addressResponse =
                    new ShippingAddressResponse();

            addressResponse.setFullName(address.getFullName());

            addressResponse.setMobileNumber(
                    address.getMobileNumber());

            addressResponse.setAddressLine(
                    address.getAddressLine());

            addressResponse.setCity(address.getCity());

            addressResponse.setState(address.getState());

            addressResponse.setPinCode(address.getPinCode());

            response.setShippingAddress(addressResponse);
        }

        // Get all purchased products.
        List<OrderItem> orderItems = orderItemRepository
                .findByOrder_OrderIdOrderByOrderItemIdAsc(orderId);

        List<OrderItemResponse> itemResponses = new ArrayList<>();

        for (OrderItem item : orderItems) {

            OrderItemResponse itemResponse =
                    new OrderItemResponse();

            itemResponse.setProductId(
                    item.getProduct().getProductId());

            itemResponse.setProductName(
                    item.getProduct().getProductName());

            itemResponse.setProductImage(
                    item.getProduct().getProductImage());

            itemResponse.setQuantity(item.getQuantity());

            itemResponse.setUnitPrice(item.getUnitPrice());

            itemResponse.setSubtotal(item.getSubtotal());

            itemResponses.add(itemResponse);
        }

        response.setItems(itemResponses);

        // Estimate delivery within 3 to 7 days.
        String deliveryKey = "deliveryDate_" + orderId;

        LocalDate deliveryDate =
                (LocalDate) session.getAttribute(deliveryKey);

        if (deliveryDate == null) {

            int deliveryDays =
                    ThreadLocalRandom.current().nextInt(3, 8);

            LocalDate orderDate = order.getOrderDate() == null
                    ? LocalDate.now()
                    : order.getOrderDate().toLocalDate();

            deliveryDate = orderDate.plusDays(deliveryDays);

            session.setAttribute(deliveryKey, deliveryDate);
        }

        response.setDeliveryDate(deliveryDate);

        return ResponseEntity.ok(response);
    }

    // Convert Order entity into admin response DTO.
    static AdminOrderResponse convertToResponse(Order order) {

        AdminOrderResponse response = new AdminOrderResponse();

        response.setOrderId(order.getOrderId());

        response.setOrderDate(order.getOrderDate());

        response.setTotalAmount(order.getTotalAmount());

        response.setOrderStatus(order.getOrderStatus());

        response.setPaymentStatus(order.getPaymentStatus());

        if (order.getCustomer() != null) {

            response.setCustomerName(
                    order.getCustomer().getCustomername());
        }

        return response;
    }

    private boolean isAdmin(HttpSession session) {

        return Boolean.TRUE.equals(session.getAttribute("loggedIn"))
                && "admin".equals(session.getAttribute("loginType"));
    }
}