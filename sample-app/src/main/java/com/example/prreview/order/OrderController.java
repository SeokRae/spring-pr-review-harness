package com.example.prreview.order;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/{orderId}")
    public OrderResponse getOrder(@PathVariable Long orderId) {
        return OrderResponse.from(orderService.findById(orderId));
    }

    @GetMapping(params = "userId")
    public List<OrderResponse> getOrdersByUser(@RequestParam Long userId) {
        return orderService.findByUserId(userId).stream()
                .map(OrderResponse::from)
                .toList();
    }
}
