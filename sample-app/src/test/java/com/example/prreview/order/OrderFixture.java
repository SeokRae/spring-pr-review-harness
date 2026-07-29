package com.example.prreview.order;

import java.math.BigDecimal;

public final class OrderFixture {

    private OrderFixture() {
    }

    public static Order order(Long userId, String amount) {
        return new Order(userId, new BigDecimal(amount));
    }
}
