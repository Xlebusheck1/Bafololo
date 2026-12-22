package com.example.bafololo;

import com.example.bafololo.dto.response.OrderResponse;
import com.example.bafololo.dto.response.OrderStatusResponse;
import com.example.bafololo.entity.OrderStatus;
import com.example.bafololo.exception.NotFoundException;
import com.example.bafololo.service.OrderReactiveService;
import com.example.bafololo.service.OrderService;
import org.junit.jupiter.api.Test;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class OrderReactiveServiceTests {

    private final OrderService orderService = mock(OrderService.class);
    private final OrderReactiveService reactiveService = new OrderReactiveService(orderService);

    @Test
    void emitsStatusAndCompletesAfterDelivery() {
        when(orderService.getOrder(1L)).thenReturn(response(OrderStatus.CREATED),
                response(OrderStatus.CONFIRMED), response(OrderStatus.DELIVERED));

        StepVerifier.create(reactiveService.streamStatus(1L))
                .expectNext(new OrderStatusResponse(1L, OrderStatus.CREATED))
                .expectNext(new OrderStatusResponse(1L, OrderStatus.CONFIRMED))
                .expectNext(new OrderStatusResponse(1L, OrderStatus.DELIVERED))
                .expectComplete()
                .verify(Duration.ofSeconds(10));
    }

    @Test
    void completesAfterCancellation() {
        when(orderService.getOrder(1L)).thenReturn(response(OrderStatus.CANCELLED));

        StepVerifier.create(reactiveService.streamStatus(1L))
                .expectNext(new OrderStatusResponse(1L, OrderStatus.CANCELLED))
                .expectComplete()
                .verify(Duration.ofSeconds(5));
    }

    @Test
    void reportsMissingOrder() {
        when(orderService.getOrder(99L)).thenThrow(new NotFoundException("Order not found"));

        StepVerifier.create(reactiveService.streamStatus(99L))
                .expectError(NotFoundException.class)
                .verify(Duration.ofSeconds(5));
    }

    private OrderResponse response(OrderStatus status) {
        return new OrderResponse(1L, 1L, 1L, 1, BigDecimal.TEN, "Flower street, 10",
                LocalDate.now(), status);
    }
}
