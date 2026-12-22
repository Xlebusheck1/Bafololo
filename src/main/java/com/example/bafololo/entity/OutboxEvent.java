package com.example.bafololo.entity;

import com.example.bafololo.event.OrderEvent;
import com.example.bafololo.event.OrderEventType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "order_outbox", uniqueConstraints = @UniqueConstraint(columnNames = {"order_id", "event_type"}))
public class OutboxEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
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

    private Instant publishedAt;

    protected OutboxEvent() {
    }

    public OutboxEvent(OrderEventType type, FlowerOrder order) {
        this.eventId = UUID.randomUUID();
        this.type = type;
        this.orderId = order.id();
        this.bouquetId = order.bouquetId();
        this.quantity = order.quantity();
        this.occurredAt = Instant.now();
    }

    public OrderEvent toEvent() {
        return new OrderEvent(eventId, type, orderId, bouquetId, quantity, occurredAt);
    }

    public void markPublished() {
        publishedAt = Instant.now();
    }
}
