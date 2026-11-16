package com.shopstream.productservice.model;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
// arraylist is a resizable implementation of interface list

public class Playground {
    public static void main(String[] args) {
        List<Product> products = new ArrayList<>();
        products.add(new Product(1L, "Laptop", "14-inch laptop", new BigDecimal("899.99")));
        products.add(new Product(2L, "Mouse", "Wireless mouse", new BigDecimal("19.99")));

        for (Product p : products) {
            System.out.println(p.getName() + " - " + p.getPrice());
        }
    }
}
