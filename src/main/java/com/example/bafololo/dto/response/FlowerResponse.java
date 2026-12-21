package com.example.bafololo.dto.response;

import java.math.BigDecimal;

public record FlowerResponse(Long id, String name, String color, String season, BigDecimal price) {
}
