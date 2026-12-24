package com.shopstream.productservice.service;

import com.shopstream.productservice.dto.CategoryResponse;
import com.shopstream.productservice.dto.CreateCategoryRequest;
import com.shopstream.productservice.exception.CategoryInUseException;
import com.shopstream.productservice.exception.CategoryNotFoundException;
import com.shopstream.productservice.exception.DuplicateCategoryException;
import com.shopstream.productservice.model.Category;
import com.shopstream.productservice.repository.CategoryRepository;
import com.shopstream.productservice.repository.ProductRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public CategoryService(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    public List<CategoryResponse> getAllCategories() {
        return categoryRepository.findAll().stream().map(CategoryResponse::from).toList();
    }

    public CategoryResponse createCategory(CreateCategoryRequest request) {
        if (categoryRepository.existsByName(request.name())) {
            throw new DuplicateCategoryException(request.name());
        }
        try {
            return CategoryResponse.from(categoryRepository.saveAndFlush(new Category(request.name())));
        } catch (DataIntegrityViolationException e) {
            // Lost a race with a concurrent request: the unique constraint on name rejected the insert.
            throw new DuplicateCategoryException(request.name());
        }
    }

    public void deleteCategory(Long id) {
        if (!categoryRepository.existsById(id)) {
            throw new CategoryNotFoundException(id);
        }
        if (productRepository.existsByCategoryId(id)) {
            throw new CategoryInUseException(id);
        }
        categoryRepository.deleteById(id);
    }
}
