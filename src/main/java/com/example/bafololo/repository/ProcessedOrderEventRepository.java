package com.example.bafololo.repository;

import com.example.bafololo.entity.ProcessedOrderEvent;
import com.example.bafololo.event.OrderEventType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.UUID;

public interface ProcessedOrderEventRepository extends JpaRepository<ProcessedOrderEvent, UUID> {

    @Modifying
    @Query(value = """
            INSERT INTO processed_order_events (event_id, event_type, order_id, bouquet_id, quantity, occurred_at)
            VALUES (:eventId, :type, :orderId, :bouquetId, :quantity, :occurredAt)
            ON CONFLICT DO NOTHING
            """, nativeQuery = true)
    int recordEvent(UUID eventId, String type, Long orderId, Long bouquetId, int quantity, Instant occurredAt);

    @Query("select coalesce(sum(e.quantity), 0) from ProcessedOrderEvent e where e.bouquetId = :bouquetId and e.type = :type")
    long totalQuantity(Long bouquetId, OrderEventType type);
}
