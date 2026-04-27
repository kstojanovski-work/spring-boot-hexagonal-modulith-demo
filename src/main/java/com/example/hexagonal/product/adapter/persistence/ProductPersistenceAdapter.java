package com.example.hexagonal.product.adapter.persistence;

import com.example.hexagonal.product.application.port.out.LoadProductPort;
import com.example.hexagonal.product.adapter.persistence.jpa.ProductJpaEntity;
import com.example.hexagonal.product.adapter.persistence.jpa.SpringDataProductRepository;
import com.example.hexagonal.product.api.ProductCatalog;
import com.example.hexagonal.product.api.ProductInfo;
import com.example.hexagonal.product.domain.model.Product;
import com.example.hexagonal.shared.model.Money;
import org.springframework.stereotype.Component;

import java.util.Currency;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Component
class ProductPersistenceAdapter implements ProductCatalog, LoadProductPort {

    private final SpringDataProductRepository repository;

    ProductPersistenceAdapter(SpringDataProductRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<ProductInfo> findProduct(UUID productId) {
        return loadProduct(productId)
                .map(product -> new ProductInfo(product.id(), product.name(), product.price()));
    }

    @Override
    public Optional<Product> loadProduct(UUID productId) {
        return repository.findById(Objects.requireNonNull(productId, "productId must not be null"))
                .map(this::toDomain);
    }

    private Product toDomain(ProductJpaEntity entity) {
        return new Product(
                entity.getId(),
                entity.getName(),
                new Money(entity.getPriceAmount(), Currency.getInstance(entity.getPriceCurrency()))
        );
    }
}
