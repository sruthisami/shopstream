package com.shopstream.productservice.repository;

import com.shopstream.productservice.model.Product;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class ProductRepository {

    private final List<Product> products = new CopyOnWriteArrayList<>();
    private final AtomicLong idSequence = new AtomicLong(0);

    public ProductRepository() {
        save(new Product(null, "Laptop", "14-inch laptop", new BigDecimal("899.99")));
        save(new Product(null, "Mouse", "Wireless mouse", new BigDecimal("19.99")));
    }

    public List<Product> findAll() {
        return List.copyOf(products);
    }

    public Optional<Product> findById(Long id) {
        return products.stream()
                .filter(p -> p.getId().equals(id))
                .findFirst();
    }

    public Product save(Product product) {
        Product saved = new Product(
                idSequence.incrementAndGet(),
                product.getName(),
                product.getDescription(),
                product.getPrice());
        products.add(saved);
        return saved;
    }
}