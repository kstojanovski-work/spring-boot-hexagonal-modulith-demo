package com.example.hexagonal.order.application.cancel;

import com.example.hexagonal.order.application.port.out.LoadOrderPort;
import com.example.hexagonal.order.application.port.out.SaveOrderPort;
import com.example.hexagonal.order.api.OrderNotFoundException;
import com.example.hexagonal.shared.model.Money;
import com.example.hexagonal.order.domain.model.Order;
import com.example.hexagonal.order.domain.model.OrderLine;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CancelOrderServiceTest {

    private static final UUID PRODUCT_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");

    @Test
    void cancelsAnExistingOrderThroughOutputPorts() {
        Order order = order();
        var orders = new InMemoryOrders(order);
        var service = new CancelOrderService(orders, orders);

        var cancelledOrder = service.cancelOrder(order.id());

        assertThat(cancelledOrder.id()).isEqualTo(order.id());
        assertThat(cancelledOrder.status()).isEqualTo("CANCELLED");
        assertThat(orders.savedOrder.status().name()).isEqualTo("CANCELLED");
    }

    @Test
    void rejectsCancellingMissingOrders() {
        var missingOrderId = UUID.randomUUID();
        var service = new CancelOrderService(new InMemoryOrders(null), order -> order);

        assertThatThrownBy(() -> service.cancelOrder(missingOrderId))
                .isInstanceOf(OrderNotFoundException.class)
                .hasMessage("Order not found: " + missingOrderId);
    }

    private static Order order() {
        return Order.place("ORD-LEARN01", "learner@example.com", List.of(
                new OrderLine(PRODUCT_ID, "Clean Architecture Book", 1, Money.eur("42.00"))
        ), Instant.parse("2026-04-24T12:00:00Z"));
    }

    private static class InMemoryOrders implements LoadOrderPort, SaveOrderPort {

        private final Order existingOrder;
        private Order savedOrder;

        private InMemoryOrders(Order existingOrder) {
            this.existingOrder = existingOrder;
        }

        @Override
        public Optional<Order> loadOrder(UUID orderId) {
            return Optional.ofNullable(existingOrder)
                    .filter(order -> order.id().equals(orderId));
        }

        @Override
        public List<Order> loadOrders() {
            return existingOrder == null ? List.of() : List.of(existingOrder);
        }

        @Override
        public Order saveOrder(Order order) {
            this.savedOrder = order;
            return order;
        }
    }
}
