package com.example.hexagonal.product.application.get;

import com.example.hexagonal.product.application.model.ProductView;

import java.util.UUID;

public interface GetProductQuery {

    ProductView getProduct(UUID productId);
}
