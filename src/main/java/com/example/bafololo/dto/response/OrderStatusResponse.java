package com.example.bafololo.dto.response;

import com.example.bafololo.entity.OrderStatus;

public record OrderStatusResponse(Long orderId, OrderStatus status) {
}
