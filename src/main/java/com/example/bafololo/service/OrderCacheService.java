package com.example.bafololo.service;

import com.example.bafololo.dto.response.OrderResponse;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrderCacheService {

    private final OrderService orderService;

    public OrderCacheService(OrderService orderService) {
        this.orderService = orderService;
    }

    @Cacheable(cacheNames = "order", key = "#id")
    public OrderResponse getOrder(Long id) {
        return orderService.getOrder(id);
    }

    @Cacheable(cacheNames = "customerOrders", key = "#customerId")
    public List<OrderResponse> getCustomerOrders(Long customerId) {
        return orderService.getCustomerOrders(customerId);
    }
}
