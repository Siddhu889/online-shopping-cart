package com.onlineshopping.backend.controller;

import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.onlineshopping.backend.dto.MessageResponse;
import com.onlineshopping.backend.service.OrderHistoryService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/orders")
public class OrderHistoryController {

    private final OrderHistoryService service;

    public OrderHistoryController(OrderHistoryService service) {

        this.service = service;
    }

    @GetMapping("/history")
    public ResponseEntity<?> history(HttpServletRequest request) {

        // 1. Retrieve the existing session.

        HttpSession session = request.getSession(false);

        // 2. Check whether the user is logged in.

        if (session == null ||
                !Boolean.TRUE.equals(session.getAttribute("loggedIn"))) {

            return ResponseEntity.status(401)
                    .body(new MessageResponse(
                            false, "Please login first"));
        }

        // 3. Allow only customers.

        if (!"customer".equals(session.getAttribute("loginType"))) {

            return ResponseEntity.status(403)
                    .body(new MessageResponse(
                            false, "Customer access required"));
        }

        // 4. Retrieve customer ID from the session.

        Integer customerId =
                (Integer) session.getAttribute("customerId");

        // 5. Validate customer ID.

        if (customerId == null || customerId <= 0) {

            return ResponseEntity.status(401)
                    .body(new MessageResponse(
                            false, "Please login again"));
        }

        // 6. Retrieve and return customer order history.

        return ResponseEntity.ok(
                service.getHistory(customerId));
    }
}