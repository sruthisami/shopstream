package com.shopstream.productservice.controller;

import com.shopstream.productservice.docs.BadRequestResponse;
import com.shopstream.productservice.docs.NotFoundResponse;
import com.shopstream.productservice.dto.ProductRequest;
import com.shopstream.productservice.dto.ProductResponse;
import com.shopstream.productservice.service.ProductService;
import jakarta.validation.Valid;
import com.shopstream.productservice.dto.PageResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PutMapping;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springdoc.core.annotations.ParameterObject;

import java.util.List;

@Tag(name = "Products", description = "Create, read, update and delete products")
@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @Operation(summary = "List products (paged, sortable)")
    @ApiResponse(responseCode = "200", description = "A page of products")
    @BadRequestResponse(description = "Unsupported sort field (allowed: id, name, price)")
    @GetMapping
    public PageResponse<ProductResponse> getProducts(@ParameterObject @PageableDefault(sort = "id") Pageable pageable) {
        return productService.getProducts(pageable);
    }

    @Operation(summary = "Get a product by id")
    @ApiResponse(responseCode = "200", description = "The product")
    @NotFoundResponse(description = "Product not found")
    @GetMapping("/{id}")
    public ProductResponse getProduct(@PathVariable Long id) {
        return productService.getProductById(id);
    }

    @Operation(summary = "Create a product")
    @ApiResponse(responseCode = "201", description = "Product created")
    @BadRequestResponse(description = "Validation failed, malformed JSON or unknown category")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse createProduct(@Valid @RequestBody ProductRequest request) {
        return productService.createProduct(request);
    }

    @Operation(summary = "Update a product")
    @ApiResponse(responseCode = "200", description = "Product updated")
    @BadRequestResponse(description = "Validation failed, malformed JSON, unknown category or non-numeric id")
    @NotFoundResponse(description = "Product not found")
    @PutMapping("/{id}")
    public ProductResponse updateProduct(@PathVariable Long id, @Valid @RequestBody ProductRequest request) {
        return productService.updateProduct(id, request);
    }

    @Operation(summary = "Delete a product")
    @ApiResponse(responseCode = "204", description = "Product deleted")
    @NotFoundResponse(description = "Product not found")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
    }
}
