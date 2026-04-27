package com.example.hexagonal.product.application.get;

import com.example.hexagonal.product.api.ProductNotFoundException;
import com.example.hexagonal.shared.model.Money;
import com.example.hexagonal.product.domain.model.Product;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GetProductServiceTest {

    private static final UUID PRODUCT_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");

    private final GetProductService service = new GetProductService(productId -> Optional.ofNullable(Map.of(
            PRODUCT_ID, new Product(PRODUCT_ID, "Clean Architecture Book", Money.eur("42.00"))
    ).get(productId)));

    @Test
    void getsAProductById() {
        var product = service.getProduct(PRODUCT_ID);

        assertThat(product.id()).isEqualTo(PRODUCT_ID);
        assertThat(product.name()).isEqualTo("Clean Architecture Book");
        assertThat(product.priceAmount()).isEqualByComparingTo("42.00");
        assertThat(product.currency()).isEqualTo("EUR");
    }

    @Test
    void rejectsUnknownProducts() {
        var unknownProductId = UUID.randomUUID();

        assertThatThrownBy(() -> service.getProduct(unknownProductId))
                .isInstanceOf(ProductNotFoundException.class)
                .hasMessage("Product not found: " + unknownProductId);
    }
}
