package com.example.bafololo.service;

import com.example.bafololo.dto.request.BouquetRequest;
import com.example.bafololo.dto.request.FlowerRequest;
import com.example.bafololo.dto.response.BouquetResponse;
import com.example.bafololo.dto.response.FlowerResponse;
import com.example.bafololo.entity.Bouquet;
import com.example.bafololo.entity.Flower;
import com.example.bafololo.exception.ConflictException;
import com.example.bafololo.exception.NotFoundException;
import com.example.bafololo.repository.BouquetRepository;
import com.example.bafololo.repository.FlowerRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CatalogService {

    private final FlowerRepository flowerRepository;
    private final BouquetRepository bouquetRepository;

    public CatalogService(FlowerRepository flowerRepository, BouquetRepository bouquetRepository) {
        this.flowerRepository = flowerRepository;
        this.bouquetRepository = bouquetRepository;
    }

    public FlowerResponse createFlower(FlowerRequest request) {
        Flower flower = new Flower(flowerRepository.nextId(), request.name(), request.color(),
                request.season(), request.price());
        return toResponse(flowerRepository.save(flower));
    }

    public List<FlowerResponse> getFlowers() {
        return flowerRepository.findAll().stream().map(this::toResponse).toList();
    }

    public synchronized void deleteFlower(Long id) {
        if (!flowerRepository.existsById(id)) {
            throw new NotFoundException("Flower not found: " + id);
        }
        if (bouquetRepository.findAll().stream().anyMatch(bouquet -> bouquet.flowerIds().contains(id))) {
            throw new ConflictException("Flower is used in a bouquet");
        }
        flowerRepository.deleteById(id);
    }

    public synchronized BouquetResponse createBouquet(BouquetRequest request) {
        return saveBouquet(bouquetRepository.nextId(), request);
    }

    public List<BouquetResponse> getBouquets() {
        return bouquetRepository.findAll().stream().map(this::toResponse).toList();
    }

    public BouquetResponse getBouquet(Long id) {
        return toResponse(findBouquet(id));
    }

    public synchronized BouquetResponse updateBouquet(Long id, BouquetRequest request) {
        findBouquet(id);
        return saveBouquet(id, request);
    }

    public synchronized BouquetResponse reserveBouquet(Long id, int quantity) {
        Bouquet bouquet = findBouquet(id);
        if (quantity > bouquet.availableQuantity()) {
            throw new ConflictException("Not enough bouquets in stock");
        }
        return toResponse(changeQuantity(bouquet, bouquet.availableQuantity() - quantity));
    }

    public synchronized void returnBouquet(Long id, int quantity) {
        Bouquet bouquet = findBouquet(id);
        if (quantity > Integer.MAX_VALUE - bouquet.availableQuantity()) {
            throw new ConflictException("Stock limit exceeded");
        }
        changeQuantity(bouquet, bouquet.availableQuantity() + quantity);
    }

    private Bouquet findBouquet(Long id) {
        return bouquetRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Bouquet not found: " + id));
    }

    private Bouquet changeQuantity(Bouquet bouquet, int quantity) {
        Bouquet updated = new Bouquet(bouquet.id(), bouquet.name(), bouquet.description(), bouquet.price(),
                bouquet.category(), bouquet.flowerIds(), quantity);
        return bouquetRepository.save(updated);
    }

    private BouquetResponse saveBouquet(Long id, BouquetRequest request) {
        for (Long flowerId : request.flowerIds()) {
            if (!flowerRepository.existsById(flowerId)) {
                throw new NotFoundException("Flower not found: " + flowerId);
            }
        }

        Bouquet bouquet = new Bouquet(id, request.name(), request.description(), request.price(),
                request.category(), List.copyOf(request.flowerIds()), request.availableQuantity());
        return toResponse(bouquetRepository.save(bouquet));
    }

    private FlowerResponse toResponse(Flower flower) {
        return new FlowerResponse(flower.id(), flower.name(), flower.color(), flower.season(), flower.price());
    }

    private BouquetResponse toResponse(Bouquet bouquet) {
        return new BouquetResponse(bouquet.id(), bouquet.name(), bouquet.description(), bouquet.price(),
                bouquet.category(), bouquet.flowerIds(), bouquet.availableQuantity());
    }
}
