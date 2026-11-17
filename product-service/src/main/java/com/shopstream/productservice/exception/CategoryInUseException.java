package com.shopstream.productservice.exception;

public class CategoryInUseException extends RuntimeException {

    public CategoryInUseException(Long id) {
        super("Category " + id + " is still used by products");
    }
}
