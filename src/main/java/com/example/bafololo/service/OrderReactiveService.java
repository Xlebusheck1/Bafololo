package com.example.bafololo.service;

import com.example.bafololo.dto.response.OrderStatusResponse;
import com.example.bafololo.entity.OrderStatus;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.Duration;

@Service
public class OrderReactiveService {

    private final OrderService orderService;

    public OrderReactiveService(OrderService orderService) {
        this.orderService = orderService;
    }

    public Flux<OrderStatusResponse> streamStatus(Long orderId) {
        Mono<OrderStatusResponse> snapshot = Mono.fromCallable(() -> {
            var order = orderService.getOrder(orderId);
            return new OrderStatusResponse(order.id(), order.status());
        }).subscribeOn(Schedulers.boundedElastic());

        return snapshot.repeatWhen(completed -> completed.delayElements(Duration.ofSeconds(2)))
                .takeUntil(response -> response.status() == OrderStatus.DELIVERED
                        || response.status() == OrderStatus.CANCELLED);
    }
}
