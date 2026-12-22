package com.example.bafololo.event;

import java.time.Instant;
import java.util.UUID;

public record OrderEvent(UUID eventId, OrderEventType type, Long orderId,
                         Long bouquetId, int quantity, Instant occurredAt) {

    public OrderEvent {
        if (eventId == null || type == null || orderId == null || bouquetId == null
                || orderId <= 0 || bouquetId <= 0 || quantity <= 0 || occurredAt == null) {
            throw new IllegalArgumentException("Invalid order event");
        }
    }
}
