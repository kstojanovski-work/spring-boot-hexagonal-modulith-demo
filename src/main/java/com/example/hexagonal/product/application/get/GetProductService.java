package com.example.hexagonal.product.application.get;

import com.example.hexagonal.product.application.model.ProductView;
import com.example.hexagonal.product.application.port.out.LoadProductPort;
import com.example.hexagonal.product.api.ProductNotFoundException;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class GetProductService implements GetProductQuery {

    private final LoadProductPort loadProductPort;

    public GetProductService(LoadProductPort loadProductPort) {
        this.loadProductPort = loadProductPort;
    }

    @Override
    public ProductView getProduct(UUID productId) {
        return loadProductPort.loadProduct(productId)
                .map(ProductView::from)
                .orElseThrow(() -> new ProductNotFoundException(productId));
    }
}
