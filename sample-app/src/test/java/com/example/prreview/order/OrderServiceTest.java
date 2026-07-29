package com.example.prreview.order;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Test
    void 사용자의_주문_목록을_조회한다() {
        // given
        Long userId = 1L;
        List<Order> orders = List.of(
                OrderFixture.order(userId, "10000"),
                OrderFixture.order(userId, "20000"));
        when(orderRepository.findByUserId(userId)).thenReturn(orders);
        OrderService orderService = new OrderService(orderRepository);

        // when
        List<Order> found = orderService.findByUserId(userId);

        // then
        assertThat(found).hasSize(2);
    }
}
