package com.shopstream.productservice.service;

import com.shopstream.productservice.dto.CreateProductRequest;
import com.shopstream.productservice.dto.ProductResponse;
import com.shopstream.productservice.exception.InvalidCategoryException;
import com.shopstream.productservice.exception.ProductNotFoundException;
import com.shopstream.productservice.model.Category;
import com.shopstream.productservice.model.Product;
import com.shopstream.productservice.repository.CategoryRepository;
import com.shopstream.productservice.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> getAllProducts() {
        return productRepository.findAll().stream()
                .map(ProductResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
        return ProductResponse.from(product);
    }

    @Transactional
    public ProductResponse createProduct(CreateProductRequest request) {
        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new InvalidCategoryException(request.categoryId()));
        Product product = new Product(request.name(), request.description(), request.price(), category);
        return ProductResponse.from(productRepository.save(product));
    }
}