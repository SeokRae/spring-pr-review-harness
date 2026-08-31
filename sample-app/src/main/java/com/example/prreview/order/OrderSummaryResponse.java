package com.example.prreview.order;

import java.math.BigDecimal;

public record OrderSummaryResponse(Long orderId, BigDecimal amount, String userEmail) {
}
