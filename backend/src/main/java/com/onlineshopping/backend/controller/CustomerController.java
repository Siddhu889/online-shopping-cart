package com.onlineshopping.backend.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.onlineshopping.backend.dto.CustomerSummaryResponse;
import com.onlineshopping.backend.dto.MessageResponse;

import com.onlineshopping.backend.entity.Customer;

import com.onlineshopping.backend.service.CustomerService;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {

        this.customerService = customerService;
    }

    // Display all customers or search by name and email.
    @GetMapping
    public ResponseEntity<?> getAllCustomers(
            @RequestParam(value = "search", required = false)
            String search,
            HttpSession session) {

        if (!isAdmin(session)) {

            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new MessageResponse(
                            false, "Admin access required"));
        }

        List<Customer> customers;

        if (search == null || search.trim().isEmpty()) {

            customers = customerService.getAllUsers();

        } else {

            customers = customerService.searchUsers(search);
        }

        List<CustomerSummaryResponse> responses =
                new ArrayList<>();

        for (Customer customer : customers) {

            CustomerSummaryResponse response =
                    new CustomerSummaryResponse();

            response.setCustomerId(customer.getCustomerID());

            response.setName(customer.getCustomername());

            response.setEmail(customer.getEmail());

            response.setPhoneNumber(customer.getPhoneNumber());

            response.setRegistrationDate(
                    customer.getRegistrationDate());

            response.setStatus(customer.getStatus());

            responses.add(response);
        }

        return ResponseEntity.ok(responses);
    }

    // Change customer status between Active and Blocked.
    @PatchMapping("/{id}/status")
    public ResponseEntity<MessageResponse> changeStatus(
            @PathVariable("id") int id,
            HttpSession session) {

        if (!isAdmin(session)) {

            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new MessageResponse(
                            false, "Admin access required"));
        }

        String result = customerService.changeStatus(id);

        if ("User status updated successfully".equals(result)) {

            return ResponseEntity.ok(
                    new MessageResponse(true, result));
        }

        if ("User not found".equals(result)) {

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new MessageResponse(false, result));
        }

        return ResponseEntity.badRequest()
                .body(new MessageResponse(false, result));
    }

    // Delete a customer.
    @DeleteMapping("/{id}")
    public ResponseEntity<MessageResponse> deleteCustomer(
            @PathVariable("id") int id,
            HttpSession session) {

        if (!isAdmin(session)) {

            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new MessageResponse(
                            false, "Admin access required"));
        }

        String result = customerService.deleteUser(id);

        if ("User deleted successfully".equals(result)) {

            return ResponseEntity.ok(
                    new MessageResponse(true, result));
        }

        if ("User not found".equals(result)) {

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new MessageResponse(false, result));
        }

        return ResponseEntity.badRequest()
                .body(new MessageResponse(false, result));
    }

    private boolean isAdmin(HttpSession session) {

        return Boolean.TRUE.equals(session.getAttribute("loggedIn"))
                && "admin".equals(session.getAttribute("loginType"));
    }
}