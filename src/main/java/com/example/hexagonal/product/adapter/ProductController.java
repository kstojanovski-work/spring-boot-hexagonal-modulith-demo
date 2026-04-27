package com.example.hexagonal.product.adapter;

import com.example.hexagonal.product.application.get.GetProductQuery;
import com.example.hexagonal.product.application.model.ProductView;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/products")
class ProductController {

    private final GetProductQuery getProductQuery;

    ProductController(GetProductQuery getProductQuery) {
        this.getProductQuery = getProductQuery;
    }

    @GetMapping("/{productId}")
    ProductView getProduct(@PathVariable UUID productId) {
        return getProductQuery.getProduct(productId);
    }
}
