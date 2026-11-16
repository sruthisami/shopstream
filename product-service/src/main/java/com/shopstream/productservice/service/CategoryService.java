package com.shopstream.productservice.service;

import com.shopstream.productservice.dto.CreateCategoryRequest;
import com.shopstream.productservice.exception.DuplicateCategoryException;
import com.shopstream.productservice.model.Category;
import com.shopstream.productservice.repository.CategoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    public Category createCategory(CreateCategoryRequest request) {
        if (categoryRepository.existsByName(request.name())) {
            throw new DuplicateCategoryException(request.name());
        }
        return categoryRepository.save(new Category(request.name()));
    }
}