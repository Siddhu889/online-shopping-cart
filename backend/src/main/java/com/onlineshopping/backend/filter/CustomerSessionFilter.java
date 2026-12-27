package com.onlineshopping.backend.filter;

import java.io.IOException;

import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.onlineshopping.backend.entity.Customer;
import com.onlineshopping.backend.service.CustomerService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Component
public class CustomerSessionFilter extends OncePerRequestFilter {

    private final CustomerService customerService;

    public CustomerSessionFilter(
            CustomerService customerService) {

        this.customerService = customerService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        // Check an existing customer session.

        if (session != null &&
                Boolean.TRUE.equals(session.getAttribute("loggedIn")) &&
                "customer".equals(session.getAttribute("loginType"))) {

            String email =
                    (String) session.getAttribute("email");

            Integer customerId =
                    (Integer) session.getAttribute("customerId");

            Customer customer = null;

            if (email != null) {

                customer = customerService.getCustomerByEmail(email);
            }

            // End the session if the account is blocked or deleted.

            if (customer == null ||
                    customerId == null ||
                    !customerId.equals(customer.getCustomerID()) ||
                    !"Active".equalsIgnoreCase(customer.getStatus())) {

                session.invalidate();
            }
        }

        // Continue to the requested controller.

        filterChain.doFilter(request, response);
    }
}