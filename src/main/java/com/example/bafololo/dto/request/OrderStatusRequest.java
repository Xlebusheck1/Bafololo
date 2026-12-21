package com.example.bafololo.dto.request;

import com.example.bafololo.entity.OrderStatus;
import jakarta.validation.constraints.NotNull;

public record OrderStatusRequest(@NotNull OrderStatus status) {
}
