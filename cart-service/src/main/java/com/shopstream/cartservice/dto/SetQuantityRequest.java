package com.shopstream.cartservice.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record SetQuantityRequest(
        @NotNull @Min(1) @Max(100) Integer quantity) {
}
