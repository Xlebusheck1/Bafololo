package com.example.bafololo.service;

import com.example.bafololo.dto.response.BouquetResponse;
import com.example.bafololo.dto.response.FlowerResponse;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CatalogCacheService {

    private final CatalogService catalogService;

    public CatalogCacheService(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @Cacheable(cacheNames = "flowers", key = "'all'")
    public List<FlowerResponse> getFlowers() {
        return catalogService.getFlowers();
    }

    @Cacheable(cacheNames = "bouquets", key = "'all'")
    public List<BouquetResponse> getBouquets() {
        return catalogService.getBouquets();
    }

    @Cacheable(cacheNames = "bouquet", key = "#id")
    public BouquetResponse getBouquet(Long id) {
        return catalogService.getBouquet(id);
    }
}
