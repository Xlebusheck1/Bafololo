package com.example.bafololo.repository;

import com.example.bafololo.entity.Bouquet;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class BouquetRepository {

    private final Map<Long, Bouquet> bouquets = new ConcurrentHashMap<>();
    private final AtomicLong idCounter = new AtomicLong();

    public Long nextId() {
        return idCounter.incrementAndGet();
    }

    public Bouquet save(Bouquet bouquet) {
        bouquets.put(bouquet.id(), bouquet);
        return bouquet;
    }

    public Optional<Bouquet> findById(Long id) {
        return Optional.ofNullable(bouquets.get(id));
    }

    public List<Bouquet> findAll() {
        return bouquets.values().stream()
                .sorted(Comparator.comparing(Bouquet::id))
                .toList();
    }
}
