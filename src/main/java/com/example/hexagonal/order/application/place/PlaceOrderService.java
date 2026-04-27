package com.example.hexagonal.order.application.place;

import com.example.hexagonal.order.application.model.OrderView;
import com.example.hexagonal.order.application.port.out.OrderNumberGeneratorPort;
import com.example.hexagonal.order.application.port.out.SaveOrderPort;
import com.example.hexagonal.order.domain.model.Order;
import com.example.hexagonal.order.domain.model.OrderLine;
import com.example.hexagonal.product.api.ProductCatalog;
import com.example.hexagonal.product.api.ProductInfo;
import com.example.hexagonal.product.api.ProductNotFoundException;
import com.example.hexagonal.shared.exception.DomainException;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

@Service
public class PlaceOrderService implements PlaceOrderUseCase {

    private final ProductCatalog productCatalog;
    private final SaveOrderPort saveOrderPort;
    private final OrderNumberGeneratorPort orderNumberGeneratorPort;
    private final Clock clock;

    public PlaceOrderService(
            ProductCatalog productCatalog,
            SaveOrderPort saveOrderPort,
            OrderNumberGeneratorPort orderNumberGeneratorPort,
            Clock clock
    ) {
        this.productCatalog = productCatalog;
        this.saveOrderPort = saveOrderPort;
        this.orderNumberGeneratorPort = orderNumberGeneratorPort;
        this.clock = clock;
    }

    @Override
    public OrderView placeOrder(PlaceOrderCommand command) {
        validate(command);

        List<OrderLine> lines = command.items().stream()
                .map(this::toOrderLine)
                .toList();

        Order order = Order.place(
                orderNumberGeneratorPort.nextOrderNumber(),
                command.customerEmail(),
                lines,
                Instant.now(clock)
        );

        return OrderView.from(saveOrderPort.saveOrder(order));
    }

    private OrderLine toOrderLine(PlaceOrderCommand.Item item) {
        ProductInfo product = productCatalog.findProduct(item.productId())
                .orElseThrow(() -> new ProductNotFoundException(item.productId()));

        return new OrderLine(product.id(), product.name(), item.quantity(), product.price());
    }

    private static void validate(PlaceOrderCommand command) {
        if (command == null) {
            throw new DomainException("command must not be null");
        }
        if (command.items() == null || command.items().isEmpty()) {
            throw new DomainException("An order must contain at least one item");
        }
    }
}
