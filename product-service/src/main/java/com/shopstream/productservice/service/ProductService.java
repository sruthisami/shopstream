package com.shopstream.productservice.service;

import com.shopstream.productservice.dto.CreateProductRequest;
import com.shopstream.productservice.exception.ProductNotFoundException;
import com.shopstream.productservice.model.Product;
import com.shopstream.productservice.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    public Product createProduct(CreateProductRequest request) {
        Product product = new Product(null, request.name(), request.description(), request.price());
        return productRepository.save(product);
    }
}