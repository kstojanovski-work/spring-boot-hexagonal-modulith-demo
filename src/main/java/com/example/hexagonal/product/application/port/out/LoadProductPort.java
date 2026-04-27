package com.example.hexagonal.product.application.port.out;

import com.example.hexagonal.product.domain.model.Product;

import java.util.Optional;
import java.util.UUID;

public interface LoadProductPort {

    Optional<Product> loadProduct(UUID productId);
}
