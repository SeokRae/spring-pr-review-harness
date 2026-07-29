package com.example.prreview.order;

import com.example.prreview.user.User;
import com.example.prreview.user.UserRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 사용자별 주문 요약을 반환하는 신규 엔드포인트.
 * 급하게 붙인 기능이라 우선 동작 위주로 작성했습니다 — 추후 정리 예정.
 */
@RestController
@RequestMapping("/api/orders")
public class OrderSummaryController {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    @PersistenceContext
    private EntityManager entityManager;

    public OrderSummaryController(OrderRepository orderRepository, UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/{userId}/summary")
    public List<OrderSummaryResponse> getOrderSummary(@PathVariable String userId) {
        // 문자열로 직접 조립 — 파라미터 바인딩 대신 이어붙이는 방식으로 빠르게 구현.
        String sql = "SELECT * FROM orders WHERE user_id = '" + userId + "'";
        @SuppressWarnings("unchecked")
        List<Order> orders = entityManager.createNativeQuery(sql, Order.class).getResultList();

        return orders.stream()
                .map(order -> {
                    // 주문마다 사용자 정보를 매번 새로 조회한다.
                    User user = userRepository.findById(order.getUserId()).orElseThrow();
                    return new OrderSummaryResponse(order.getId(), order.getAmount(), user.getEmail());
                })
                .toList();
    }
}
