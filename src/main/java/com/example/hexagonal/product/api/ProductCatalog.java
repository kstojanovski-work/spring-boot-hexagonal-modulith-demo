package com.example.hexagonal.product.api;

import java.util.Optional;
import java.util.UUID;

public interface ProductCatalog {

    Optional<ProductInfo> findProduct(UUID productId);
}
