package com.example.bafololo.repository;

import com.example.bafololo.entity.FlowerOrder;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class OrderRepository {

    private final Map<Long, FlowerOrder> orders = new ConcurrentHashMap<>();
    private final AtomicLong idCounter = new AtomicLong();

    public Long nextId() {
        return idCounter.incrementAndGet();
    }

    public FlowerOrder save(FlowerOrder order) {
        orders.put(order.id(), order);
        return order;
    }

    public Optional<FlowerOrder> findById(Long id) {
        return Optional.ofNullable(orders.get(id));
    }

    public List<FlowerOrder> findByCustomerId(Long customerId) {
        return orders.values().stream()
                .filter(order -> order.customerId().equals(customerId))
                .sorted(Comparator.comparing(FlowerOrder::id))
                .toList();
    }
}
