package com.example.bafololo.entity;

import java.math.BigDecimal;

public record Flower(Long id, String name, String color, String season, BigDecimal price) {
}
