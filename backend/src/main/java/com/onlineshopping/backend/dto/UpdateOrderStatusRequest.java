package com.onlineshopping.backend.dto;

public class UpdateOrderStatusRequest {

    private String orderStatus;

    public String getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(String orderStatus) {
        this.orderStatus = orderStatus;
    }
}