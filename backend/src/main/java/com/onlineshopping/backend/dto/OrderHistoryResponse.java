package com.onlineshopping.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderHistoryResponse(

        Integer orderId,

        LocalDateTime orderDate,

        BigDecimal totalAmount,

        String orderStatus,

        String paymentMethod,

        String paymentStatus,

        List<OrderItemResponse> items

) {

}