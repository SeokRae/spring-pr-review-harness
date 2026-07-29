package com.example.prreview.order;

import java.math.BigDecimal;

public record OrderResponse(Long id, Long userId, BigDecimal amount) {

    public static OrderResponse from(Order order) {
        return new OrderResponse(order.getId(), order.getUserId(), order.getAmount());
    }
}
