package com.onlineshopping.backend.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.onlineshopping.backend.dto.LoginRequest;
import com.onlineshopping.backend.dto.LoginResponse;
import com.onlineshopping.backend.dto.RegisterRequest;
import com.onlineshopping.backend.dto.MessageResponse;

import com.onlineshopping.backend.entity.Customer;

import com.onlineshopping.backend.service.AdminService;
import com.onlineshopping.backend.service.CustomerService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final CustomerService customerService;

    private final AdminService adminService;

    public AuthController(CustomerService customerService,
                          AdminService adminService) {

        this.customerService = customerService;
        this.adminService = adminService;
    }

    // CUSTOMER REGISTRATION

    @PostMapping("/register")
    public ResponseEntity<MessageResponse> register(
            @RequestBody RegisterRequest registerRequest) {

        // 1. Check registration type.

        if (!"customer".equals(registerRequest.getRegisterType())) {

            return ResponseEntity.badRequest()
                    .body(new MessageResponse(
                            false, "Invalid registration type."));
        }

        // 2. Create customer object.

        Customer customer = new Customer();

        customer.setCustomername(registerRequest.getUsername());

        customer.setEmail(registerRequest.getEmail());

        customer.setPhoneNumber(registerRequest.getPhoneno());

        customer.setPassword(registerRequest.getPassword());

        // 3. Call customer service.

        String result = customerService.registerCustomer(
                customer,
                registerRequest.getConfirmPassword());

        // 4. Return registration result.

        if ("Success".equals(result)) {

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new MessageResponse(
                            true, "Registration successful."));
        }

        if ("This email is already registered.".equals(result)) {

            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new MessageResponse(false, result));
        }

        return ResponseEntity.badRequest()
                .body(new MessageResponse(false, result));
    }

    // CUSTOMER AND ADMIN LOGIN

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @RequestBody LoginRequest loginRequest,
            HttpServletRequest request) {

        // 1. Read login details.

        String email = loginRequest.getEmail();

        String phoneNumber = loginRequest.getPhoneno();

        String password = loginRequest.getPassword();

        String loginType = loginRequest.getLoginType();

        // 2. Check basic input.

        if (email == null || email.isBlank() ||
                phoneNumber == null || phoneNumber.isBlank() ||
                password == null || password.isBlank()) {

            return ResponseEntity.badRequest()
                    .body(new LoginResponse(
                            false,
                            "Please enter all login details.",
                            null));
        }

        String result;

        // 3. Validate customer or admin.

        if ("customer".equals(loginType)) {

            result = customerService.validateCustomer(
                    email, phoneNumber, password);

        } else if ("admin".equals(loginType)) {

            result = adminService.validateAdmin(
                    email, phoneNumber, password);

        } else {

            return ResponseEntity.badRequest()
                    .body(new LoginResponse(
                            false, "Invalid login type.", null));
        }

        // 4. Check validation result.

        if (!"Valid".equals(result)) {

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new LoginResponse(
                            false, result, null));
        }

        // 5. Find customer ID for cart and checkout.

        Integer customerId = null;

        if ("customer".equals(loginType)) {

            Customer customer =
                    customerService.getCustomerByEmail(email);

            if (customer == null ||
                    customer.getCustomerID() == null ||
                    !"Active".equalsIgnoreCase(customer.getStatus())) {

                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(new LoginResponse(
                                false,
                                "Customer account unavailable.",
                                null));
            }

            customerId = customer.getCustomerID();
        }

        // 6. Remove the previous session.

        HttpSession previousSession = request.getSession(false);

        if (previousSession != null) {

            previousSession.invalidate();
        }

        // 7. Create a fresh session.

        HttpSession session = request.getSession(true);

        session.setAttribute("email", email);

        session.setAttribute("phoneno", phoneNumber);

        session.setAttribute("loggedIn", true);

        session.setAttribute("loginType", loginType);

        if (customerId != null) {

            session.setAttribute("customerId", customerId);
        }

        // 8. Return login response.

        return ResponseEntity.ok(
                new LoginResponse(
                        true, "Login successful.", loginType));
    }

    // CUSTOMER AND ADMIN LOGOUT

    @PostMapping("/logout")
    public ResponseEntity<MessageResponse> logout(
            HttpServletRequest request) {

        HttpSession session = request.getSession(false);

        if (session != null) {

            session.invalidate();
        }

        return ResponseEntity.ok(
                new MessageResponse(
                        true, "Logout successful."));
    }
}