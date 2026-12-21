package com.example.bafololo.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record BouquetResponse(Long id, String name, String description, BigDecimal price,
                              String category, List<Long> flowerIds, int availableQuantity) {
}
