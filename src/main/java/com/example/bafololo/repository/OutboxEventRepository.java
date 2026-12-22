package com.example.bafololo.repository;

import com.example.bafololo.entity.OutboxEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface OutboxEventRepository extends JpaRepository<OutboxEvent, Long> {

    @Query(value = """
            SELECT * FROM order_outbox WHERE published_at IS NULL
            ORDER BY id LIMIT 1 FOR UPDATE
            """, nativeQuery = true)
    Optional<OutboxEvent> findNextForUpdate();

    List<OutboxEvent> findByOrderIdOrderByIdAsc(Long orderId);

    void deleteByOrderId(Long orderId);
}
