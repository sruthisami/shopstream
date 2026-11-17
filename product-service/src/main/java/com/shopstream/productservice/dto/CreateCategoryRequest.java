package com.shopstream.productservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateCategoryRequest(@Schema(example = "Electronics") @NotBlank @Size(max = 50) String name) {
}
