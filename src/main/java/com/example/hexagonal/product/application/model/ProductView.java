package com.example.hexagonal.product.application.model;

import com.example.hexagonal.product.domain.model.Product;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductView(UUID id, String name, BigDecimal priceAmount, String currency) {

    public static ProductView from(Product product) {
        return new ProductView(
                product.id(),
                product.name(),
                product.price().amount(),
                product.price().currency().getCurrencyCode()
        );
    }
}
