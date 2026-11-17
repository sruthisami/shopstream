package com.shopstream.productservice.exception;

import java.util.Set;

public class InvalidSortException extends RuntimeException {

    public InvalidSortException(String property, Set<String> allowed) {
        super("Cannot sort by '" + property + "'. Allowed fields: " + allowed);
    }
}