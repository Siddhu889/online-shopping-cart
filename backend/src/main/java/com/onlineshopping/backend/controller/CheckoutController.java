package com.onlineshopping.backend.controller;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.onlineshopping.backend.dto.MessageResponse;
import com.onlineshopping.backend.dto.PaymentRequest;
import com.onlineshopping.backend.dto.PlaceOrderRequest;
import com.onlineshopping.backend.dto.ShippingAddressRequest;

import com.onlineshopping.backend.entity.ShippingAddress;

import com.onlineshopping.backend.service.CheckoutService;
import com.onlineshopping.backend.service.PaymentService;

import jakarta.servlet.http.HttpSession;
import com.onlineshopping.backend.service.ShippingAddressService;

@RestController
@RequestMapping("/api/checkout")
public class CheckoutController {

    private final CheckoutService checkoutService;
    private final PaymentService paymentService;
    private final ShippingAddressService shippingAddressService;

    public CheckoutController(
            CheckoutService checkoutService,
            PaymentService paymentService,
            ShippingAddressService shippingAddressService) {

        this.checkoutService = checkoutService;

        this.paymentService = paymentService;

        this.shippingAddressService = shippingAddressService;
    }
    
    @PostMapping("/validate-address")
    public ResponseEntity<MessageResponse> validateAddress(
            @RequestBody ShippingAddressRequest addressRequest,
            HttpSession session) {

        // Check customer login.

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

        ShippingAddress address = convertToAddress(addressRequest);

        boolean valid =
                shippingAddressService.isValidAddress(address);

        if (!valid) {

            return ResponseEntity.badRequest()
                    .body(new MessageResponse(
                            false,
                            "Please enter valid shipping address details."));
        }

        return ResponseEntity.ok(
                new MessageResponse(
                        true, "Shipping address validated successfully."));
    }

    // Place an order using shipping and payment details.
    @PostMapping("/place-order")
    public ResponseEntity<?> placeOrder(
            @RequestBody PlaceOrderRequest request,
            HttpSession session) {

        // 1. Check customer login.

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

        // 2. Get shipping address and payment details.

        ShippingAddressRequest addressRequest =
                request.getShippingAddress();

        PaymentRequest paymentRequest =
                request.getPayment();

        if (addressRequest == null) {

            return ResponseEntity.badRequest()
                    .body(new MessageResponse(
                            false, "Shipping address is required"));
        }

        if (paymentRequest == null) {

            return ResponseEntity.badRequest()
                    .body(new MessageResponse(
                            false, "Payment details are required"));
        }

        // 3. Check payment confirmation.

        if (!paymentRequest.isPaymentConfirmed()) {

            return ResponseEntity.badRequest()
                    .body(new MessageResponse(
                            false, "Please confirm your payment"));
        }

        String paymentMethod = paymentRequest.getPaymentMethod();

        // 4. Validate simulated card payment.

        if ("debit-card".equals(paymentMethod)
                || "credit-card".equals(paymentMethod)) {

            boolean validCard = paymentService.validateCardDetails(
                    paymentRequest.getCardNumber(),
                    paymentRequest.getExpiryDate(),
                    paymentRequest.getCvv());

            if (!validCard) {

                return ResponseEntity.badRequest()
                        .body(new MessageResponse(
                                false, "Invalid demonstration card details"));
            }
        }

        // 5. Validate simulated UPI payment.

        else if ("upi".equals(paymentMethod)) {

            boolean validUpi = paymentService.validateUpiId(
                    paymentRequest.getUpiId());

            if (!validUpi) {

                return ResponseEntity.badRequest()
                        .body(new MessageResponse(
                                false, "Invalid UPI ID"));
            }
        }

        // 6. Cash on delivery is also accepted.

        else if (!"cod".equals(paymentMethod)) {

            return ResponseEntity.badRequest()
                    .body(new MessageResponse(
                            false, "Invalid payment method"));
        }

        // 7. Convert the shipping request into an entity.

        ShippingAddress address = convertToAddress(addressRequest);

        address.setFullName(addressRequest.getFullName());

        address.setMobileNumber(addressRequest.getMobileNumber());

        address.setAddressLine(addressRequest.getAddressLine());

        address.setCity(addressRequest.getCity());

        address.setState(addressRequest.getState());

        address.setPinCode(addressRequest.getPinCode());

        address.setAddressType(addressRequest.getAddressType());

        // 8. Call the checkout service.

        int orderId = checkoutService.placeOrder(
                customerId, address, paymentMethod);

        if (orderId <= 0) {

            return ResponseEntity.badRequest()
                    .body(new MessageResponse(
                            false,
                            "Unable to place order. Check cart and address."));
        }

        // 9. Store order details for order confirmation.

        session.setAttribute("orderId", orderId);

        session.setAttribute("paymentMethod", paymentMethod);

        // 10. Return the successful order information.

        Map<String, Object> response = new LinkedHashMap<>();

        response.put("success", true);

        response.put("message", "Order placed successfully");

        response.put("orderId", orderId);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }
    
    private ShippingAddress convertToAddress(
            ShippingAddressRequest request) {

        ShippingAddress address = new ShippingAddress();

        address.setFullName(request.getFullName());

        address.setMobileNumber(request.getMobileNumber());

        address.setAddressLine(request.getAddressLine());

        address.setCity(request.getCity());

        address.setState(request.getState());

        address.setPinCode(request.getPinCode());

        address.setAddressType(request.getAddressType());

        return address;
    }
}