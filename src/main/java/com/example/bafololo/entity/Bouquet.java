package com.example.bafololo.entity;

import java.math.BigDecimal;
import java.util.List;

public record Bouquet(Long id, String name, String description, BigDecimal price,
                      String category, List<Long> flowerIds, int availableQuantity) {
}
