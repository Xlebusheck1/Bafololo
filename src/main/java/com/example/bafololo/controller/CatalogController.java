package com.example.bafololo.controller;

import com.example.bafololo.dto.request.BouquetRequest;
import com.example.bafololo.dto.request.FlowerRequest;
import com.example.bafololo.dto.response.BouquetResponse;
import com.example.bafololo.dto.response.BouquetStatisticsResponse;
import com.example.bafololo.dto.response.FlowerResponse;
import com.example.bafololo.service.CatalogCacheService;
import com.example.bafololo.service.CatalogEventService;
import com.example.bafololo.service.CatalogService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class CatalogController {

    private final CatalogService catalogService;
    private final CatalogCacheService catalogCacheService;
    private final CatalogEventService catalogEventService;

    public CatalogController(CatalogService catalogService, CatalogCacheService catalogCacheService,
                             CatalogEventService catalogEventService) {
        this.catalogService = catalogService;
        this.catalogCacheService = catalogCacheService;
        this.catalogEventService = catalogEventService;
    }

    @PostMapping("/flowers")
    @ResponseStatus(HttpStatus.CREATED)
    public FlowerResponse createFlower(@Valid @RequestBody FlowerRequest request) {
        return catalogService.createFlower(request);
    }

    @GetMapping("/flowers")
    public List<FlowerResponse> getFlowers() {
        return catalogCacheService.getFlowers();
    }

    @DeleteMapping("/flowers/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteFlower(@PathVariable Long id) {
        catalogService.deleteFlower(id);
    }

    @PostMapping("/bouquets")
    @ResponseStatus(HttpStatus.CREATED)
    public BouquetResponse createBouquet(@Valid @RequestBody BouquetRequest request) {
        return catalogService.createBouquet(request);
    }

    @GetMapping("/bouquets")
    public List<BouquetResponse> getBouquets() {
        return catalogCacheService.getBouquets();
    }

    @GetMapping("/bouquets/{id}")
    public BouquetResponse getBouquet(@PathVariable Long id) {
        return catalogCacheService.getBouquet(id);
    }

    @GetMapping("/bouquets/{id}/statistics")
    public BouquetStatisticsResponse getStatistics(@PathVariable Long id) {
        return catalogEventService.getStatistics(id);
    }

    @PutMapping("/bouquets/{id}")
    public BouquetResponse updateBouquet(@PathVariable Long id, @Valid @RequestBody BouquetRequest request) {
        return catalogService.updateBouquet(id, request);
    }
}
