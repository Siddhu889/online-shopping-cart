package com.onlineshopping.backend.dto;

public class PlaceOrderRequest {

    private ShippingAddressRequest shippingAddress;
    private PaymentRequest payment;

    public ShippingAddressRequest getShippingAddress() {
        return shippingAddress;
    }

    public void setShippingAddress(ShippingAddressRequest shippingAddress) {
        this.shippingAddress = shippingAddress;
    }

    public PaymentRequest getPayment() {
        return payment;
    }

    public void setPayment(PaymentRequest payment) {
        this.payment = payment;
    }
}