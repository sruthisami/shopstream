package com.shopstream.productservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ProductRequest(
        @Schema(example = "Wireless Mouse") @NotBlank @Size(max = 100) String name,
        @Schema(example = "Ergonomic 2.4GHz wireless mouse") @Size(max = 255) String description,
        @Schema(example = "29.99") @NotNull @Positive @Digits(integer = 8, fraction = 2) BigDecimal price,
        @Schema(example = "1") @NotNull Long categoryId) {
}
