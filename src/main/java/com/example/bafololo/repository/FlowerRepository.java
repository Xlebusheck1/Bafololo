package com.example.bafololo.repository;

import com.example.bafololo.entity.Flower;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class FlowerRepository {

    private final Map<Long, Flower> flowers = new ConcurrentHashMap<>();
    private final AtomicLong idCounter = new AtomicLong();

    public Long nextId() {
        return idCounter.incrementAndGet();
    }

    public Flower save(Flower flower) {
        flowers.put(flower.id(), flower);
        return flower;
    }

    public boolean existsById(Long id) {
        return flowers.containsKey(id);
    }

    public void deleteById(Long id) {
        flowers.remove(id);
    }

    public List<Flower> findAll() {
        return flowers.values().stream()
                .sorted(Comparator.comparing(Flower::id))
                .toList();
    }
}
