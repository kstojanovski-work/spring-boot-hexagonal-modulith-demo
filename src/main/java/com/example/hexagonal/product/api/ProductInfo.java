package com.example.hexagonal.product.api;

import com.example.hexagonal.shared.model.Money;

import java.util.UUID;

public record ProductInfo(UUID id, String name, Money price) {
}
