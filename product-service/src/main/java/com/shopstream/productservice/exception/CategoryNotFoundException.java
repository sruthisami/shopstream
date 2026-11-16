package com.shopstream.productservice.exception;

public class CategoryNotFoundException extends ResourceNotFoundException {

    public CategoryNotFoundException(Long id) {
        super("Category not found with id " + id);
    }
}