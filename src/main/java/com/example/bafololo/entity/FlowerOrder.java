package com.example.bafololo.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

public record FlowerOrder(Long id, Long customerId, Long bouquetId, int quantity,
                          BigDecimal totalPrice, String deliveryAddress, LocalDate deliveryDate,
                          OrderStatus status) {
}
