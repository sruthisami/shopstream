package com.shopstream.productservice.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

public class InvalidCategoryException extends RuntimeException {

    public InvalidCategoryException(Long id) {
        super("Category not found with id " + id);
    }
}