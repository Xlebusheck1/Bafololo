package com.example.bafololo.controller;

import com.example.bafololo.dto.request.CustomerRequest;
import com.example.bafololo.dto.request.OrderRequest;
import com.example.bafololo.dto.request.OrderStatusRequest;
import com.example.bafololo.dto.response.CustomerResponse;
import com.example.bafololo.dto.response.OrderResponse;
import com.example.bafololo.service.OrderCacheService;
import com.example.bafololo.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class OrderController {

    private final OrderService orderService;
    private final OrderCacheService orderCacheService;

    public OrderController(OrderService orderService, OrderCacheService orderCacheService) {
        this.orderService = orderService;
        this.orderCacheService = orderCacheService;
    }

    @PostMapping("/customers")
    @ResponseStatus(HttpStatus.CREATED)
    public CustomerResponse createCustomer(@Valid @RequestBody CustomerRequest request) {
        return orderService.createCustomer(request);
    }

    @PostMapping("/orders")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse createOrder(@Valid @RequestBody OrderRequest request) {
        return orderService.createOrder(request);
    }

    @GetMapping("/orders/{id}")
    public OrderResponse getOrder(@PathVariable Long id) {
        return orderCacheService.getOrder(id);
    }

    @GetMapping("/customers/{id}/orders")
    public List<OrderResponse> getCustomerOrders(@PathVariable Long id) {
        return orderCacheService.getCustomerOrders(id);
    }

    @PatchMapping("/orders/{id}/status")
    public OrderResponse updateStatus(@PathVariable Long id, @Valid @RequestBody OrderStatusRequest request) {
        return orderService.updateStatus(id, request);
    }
}
