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
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CatalogService {

    private final FlowerRepository flowerRepository;
    private final BouquetRepository bouquetRepository;
    private final CacheInvalidator cacheInvalidator;

    public CatalogService(FlowerRepository flowerRepository, BouquetRepository bouquetRepository,
                          CacheInvalidator cacheInvalidator) {
        this.flowerRepository = flowerRepository;
        this.bouquetRepository = bouquetRepository;
        this.cacheInvalidator = cacheInvalidator;
    }

    public FlowerResponse createFlower(FlowerRequest request) {
        Flower flower = new Flower(request.name(), request.color(), request.season(), request.price());
        flowerRepository.save(flower);
        cacheInvalidator.evictAfterCommit("flowers", "all");
        return toResponse(flower);
    }

    @Transactional(readOnly = true)
    public List<FlowerResponse> getFlowers() {
        return flowerRepository.findAll(Sort.by("id")).stream().map(this::toResponse).toList();
    }

    public void deleteFlower(Long id) {
        if (!flowerRepository.existsById(id)) {
            throw new NotFoundException("Flower not found: " + id);
        }
        if (bouquetRepository.existsByFlowers_Id(id)) {
            throw new ConflictException("Flower is used in a bouquet");
        }
        flowerRepository.deleteById(id);
        cacheInvalidator.evictAfterCommit("flowers", "all");
    }

    public BouquetResponse createBouquet(BouquetRequest request) {
        Bouquet bouquet = new Bouquet(request.name(), request.description(), request.price(),
                request.category(), findFlowers(request.flowerIds()), request.availableQuantity());
        bouquetRepository.save(bouquet);
        cacheInvalidator.evictAfterCommit("bouquets", "all");
        return toResponse(bouquet);
    }

    @Transactional(readOnly = true)
    public List<BouquetResponse> getBouquets() {
        return bouquetRepository.findAll(Sort.by("id")).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public BouquetResponse getBouquet(Long id) {
        return toResponse(findBouquet(id));
    }

    public BouquetResponse updateBouquet(Long id, BouquetRequest request) {
        Bouquet bouquet = findBouquetForUpdate(id);
        bouquet.update(request.name(), request.description(), request.price(), request.category(),
                findFlowers(request.flowerIds()), request.availableQuantity());
        evictBouquet(id);
        return toResponse(bouquet);
    }

    public Bouquet reserveBouquet(Long id, int quantity) {
        Bouquet bouquet = findBouquetForUpdate(id);
        if (quantity > bouquet.availableQuantity()) {
            throw new ConflictException("Not enough bouquets in stock");
        }
        bouquet.setAvailableQuantity(bouquet.availableQuantity() - quantity);
        evictBouquet(id);
        return bouquet;
    }

    public void returnBouquet(Long id, int quantity) {
        Bouquet bouquet = findBouquetForUpdate(id);
        if (quantity > Integer.MAX_VALUE - bouquet.availableQuantity()) {
            throw new ConflictException("Stock limit exceeded");
        }
        bouquet.setAvailableQuantity(bouquet.availableQuantity() + quantity);
        evictBouquet(id);
    }

    private void evictBouquet(Long id) {
        cacheInvalidator.evictAfterCommit("bouquet", id);
        cacheInvalidator.evictAfterCommit("bouquets", "all");
    }

    private Bouquet findBouquet(Long id) {
        return bouquetRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Bouquet not found: " + id));
    }

    private Bouquet findBouquetForUpdate(Long id) {
        return bouquetRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new NotFoundException("Bouquet not found: " + id));
    }

    private List<Flower> findFlowers(List<Long> ids) {
        return ids.stream()
                .map(id -> flowerRepository.findById(id)
                        .orElseThrow(() -> new NotFoundException("Flower not found: " + id)))
                .toList();
    }

    private FlowerResponse toResponse(Flower flower) {
        return new FlowerResponse(flower.id(), flower.name(), flower.color(), flower.season(), flower.price());
    }

    private BouquetResponse toResponse(Bouquet bouquet) {
        return new BouquetResponse(bouquet.id(), bouquet.name(), bouquet.description(), bouquet.price(),
                bouquet.category(), bouquet.flowers().stream().map(Flower::id).toList(), bouquet.availableQuantity());
    }
}
