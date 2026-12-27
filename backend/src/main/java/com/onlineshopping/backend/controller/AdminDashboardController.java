package com.onlineshopping.backend.controller;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.onlineshopping.backend.dto.AdminDashboardResponse;
import com.onlineshopping.backend.dto.AdminOrderResponse;
import com.onlineshopping.backend.dto.DashboardSummaryResponse;
import com.onlineshopping.backend.dto.MessageResponse;
import com.onlineshopping.backend.dto.ProductResponse;

import com.onlineshopping.backend.entity.Order;
import com.onlineshopping.backend.entity.Product;

import com.onlineshopping.backend.service.CustomerService;
import com.onlineshopping.backend.service.OrderService;
import com.onlineshopping.backend.service.ProductService;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/admin")
public class AdminDashboardController {

    private final ProductService productService;

    private final CustomerService customerService;

    private final OrderService orderService;

    public AdminDashboardController(
            ProductService productService,
            CustomerService customerService,
            OrderService orderService) {

        this.productService = productService;

        this.customerService = customerService;

        this.orderService = orderService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<?> getDashboard(HttpSession session) {

        // 1. Check admin login.

        if (!Boolean.TRUE.equals(session.getAttribute("loggedIn"))
                || !"admin".equals(
                        session.getAttribute("loginType"))) {

            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new MessageResponse(
                            false, "Admin access required"));
        }

        // 2. Get all products and orders.

        List<Product> products =
                productService.getAllProducts();

        List<Order> orders =
                orderService.getAllOrders();

        // 3. Prepare dashboard summary.

        DashboardSummaryResponse summary =
                new DashboardSummaryResponse();

        summary.setTotalProducts(products.size());

        summary.setTotalUsers(
                customerService.getAllUsers().size());

        summary.setTotalOrders(orders.size());

        // Preserve the previous dashboard revenue placeholder.
        summary.setTotalRevenue(BigDecimal.ZERO);

        // 4. Get the latest five orders.

        List<AdminOrderResponse> recentOrders =
                new ArrayList<>();

        for (int i = 0; i < orders.size() && i < 5; i++) {

            Order order = orders.get(i);

            AdminOrderResponse orderResponse =
                    OrderController.convertToResponse(order);

            recentOrders.add(orderResponse);
        }

        // 5. Get products having stock below 10.

        List<Product> lowStockProducts =
                productService.getLowStockProducts(10);

        List<ProductResponse> lowStockResponses =
                new ArrayList<>();

        for (Product product : lowStockProducts) {

            ProductResponse productResponse =
                    ProductController.convertToResponse(product);

            lowStockResponses.add(productResponse);
        }

        // 6. Combine all dashboard information.

        AdminDashboardResponse dashboard =
                new AdminDashboardResponse();

        dashboard.setSummary(summary);

        dashboard.setRecentOrders(recentOrders);

        dashboard.setLowStockProducts(lowStockResponses);

        return ResponseEntity.ok(dashboard);
    }
}