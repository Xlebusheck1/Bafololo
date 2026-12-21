package com.example.bafololo.dto.response;

import com.example.bafololo.entity.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

public record OrderResponse(Long id, Long customerId, Long bouquetId, int quantity,
                            BigDecimal totalPrice, String deliveryAddress, LocalDate deliveryDate,
                            OrderStatus status) {
}
