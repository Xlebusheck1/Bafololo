package com.example.bafololo.dto.request;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;

public record OrderRequest(
        @NotNull @Positive Long customerId,
        @NotNull @Positive Long bouquetId,
        @NotNull @Positive Integer quantity,
        @NotBlank String deliveryAddress,
        @NotNull @FutureOrPresent LocalDate deliveryDate
) {
}
