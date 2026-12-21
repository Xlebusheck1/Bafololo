package com.example.bafololo.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record FlowerRequest(
        @NotBlank String name,
        @NotBlank String color,
        @NotBlank String season,
        @NotNull @DecimalMin("0.01") BigDecimal price
) {
}
