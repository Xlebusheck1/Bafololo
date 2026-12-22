package com.example.bafololo.entity;

import com.example.bafololo.event.OrderEventType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "processed_order_events", uniqueConstraints = @UniqueConstraint(columnNames = {"order_id", "event_type"}))
public class ProcessedOrderEvent {

    @Id
    private UUID eventId;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false)
    private OrderEventType type;

    @Column(name = "order_id", nullable = false)
    private Long orderId;

    @Column(nullable = false)
    private Long bouquetId;

    @Column(nullable = false)
    private int quantity;

    @Column(nullable = false)
    private Instant occurredAt;

    protected ProcessedOrderEvent() {
    }
}
