package com.onlineshopping.backend.service;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

import org.springframework.stereotype.Service;

import com.onlineshopping.backend.entity.Payment;

@Service
public class PaymentService {

    // Check the amount and payment method before checkout creates the order.
    public boolean processPayment(Payment payment) {
        if (payment == null) {
            return false;
        }

        BigDecimal amount = payment.getPaymentAmount();

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }

        String method = payment.getPaymentMethod();

        return "debit-card".equals(method)
                || "credit-card".equals(method)
                || "upi".equals(method)
                || "cod".equals(method);
    }

    // Check the demo card number, expiry date, and CVV.
    public boolean validateCardDetails(String cardNumber,
                                       String expiryDate,
                                       String cvv) {
        if (cardNumber == null || !cardNumber.trim().matches("[0-9]{16}")) {
            return false;
        }

        if (cvv == null || !cvv.trim().matches("[0-9]{3}")) {
            return false;
        }

        if (expiryDate == null) {
            return false;
        }

        return isValidExpiryDate(expiryDate.trim());
    }

    // Accept the current month or a future month in MM/yy format.
    public boolean isValidExpiryDate(String expiryDate) {
        if (expiryDate == null ||
                !expiryDate.matches("(0[1-9]|1[0-2])/[0-9]{2}")) {
            return false;
        }

        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/yy");
            YearMonth expiryMonth = YearMonth.parse(expiryDate, formatter);

            return !expiryMonth.isBefore(YearMonth.now());
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    // Check the format of a demo UPI ID.
    public boolean validateUpiId(String upiId) {
        return upiId != null
                && upiId.trim().matches("[A-Za-z0-9._-]+@[A-Za-z0-9.-]+");
    }

    // Checkout calls this after processPayment() accepts the method.
    public String getPaymentStatus(String paymentMethod) {
        if ("cod".equals(paymentMethod)) {
            return "PENDING";
        }

        return "DEMO_SUCCESS";
    }

    // Check the payment record after it has been linked to an order.
    public boolean validatePayment(Payment payment) {
        if (payment == null || payment.getOrder() == null) {
            return false;
        }

        Integer orderId = payment.getOrder().getOrderId();
        BigDecimal amount = payment.getPaymentAmount();
        String method = payment.getPaymentMethod();

        return orderId != null && orderId > 0
                && amount != null && amount.compareTo(BigDecimal.ZERO) > 0
                && method != null && !method.trim().isEmpty()
                && checkPaymentStatus(payment);
    }

    // Check whether a payment status has been assigned.
    public boolean checkPaymentStatus(Payment payment) {
        return payment != null
                && payment.getPaymentStatus() != null
                && !payment.getPaymentStatus().trim().isEmpty();
    }
}