package com.shopstream.inventoryservice.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record StockChangeRequest(
        @NotNull @Min(1) @Max(1_000_000) Integer quantity) {
}
