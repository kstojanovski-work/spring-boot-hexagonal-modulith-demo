package com.example.hexagonal.order.application.get;

import com.example.hexagonal.order.application.port.out.LoadOrderPort;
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

class GetOrderServiceTest {

    private static final UUID PRODUCT_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");

    @Test
    void loadsAnExistingOrderThroughAnOutputPort() {
        Order order = order();
        LoadOrderPort orders = new InMemoryOrders(List.of(order));
        var service = new GetOrderService(orders);

        var loadedOrder = service.getOrder(order.id());

        assertThat(loadedOrder.id()).isEqualTo(order.id());
        assertThat(loadedOrder.orderNumber()).isEqualTo("ORD-LEARN01");
        assertThat(loadedOrder.totalAmount()).isEqualByComparingTo("42.00");
    }

    @Test
    void listsOrdersNewestFirst() {
        Order olderOrder = Order.place("ORD-OLDER", "learner@example.com", List.of(
                new OrderLine(PRODUCT_ID, "Clean Architecture Book", 1, Money.eur("42.00"))
        ), Instant.parse("2026-04-24T12:00:00Z"));
        Order newerOrder = Order.place("ORD-NEWER", "learner@example.com", List.of(
                new OrderLine(PRODUCT_ID, "Clean Architecture Book", 1, Money.eur("42.00"))
        ), Instant.parse("2026-04-25T12:00:00Z"));
        var service = new GetOrderService(new InMemoryOrders(List.of(olderOrder, newerOrder)));

        var orders = service.getOrders();

        assertThat(orders).extracting("orderNumber")
                .containsExactly("ORD-NEWER", "ORD-OLDER");
    }

    @Test
    void rejectsMissingOrders() {
        var missingOrderId = UUID.randomUUID();
        var service = new GetOrderService(new InMemoryOrders(List.of()));

        assertThatThrownBy(() -> service.getOrder(missingOrderId))
                .isInstanceOf(OrderNotFoundException.class)
                .hasMessage("Order not found: " + missingOrderId);
    }

    private static Order order() {
        return Order.place("ORD-LEARN01", "learner@example.com", List.of(
                new OrderLine(PRODUCT_ID, "Clean Architecture Book", 1, Money.eur("42.00"))
        ), Instant.parse("2026-04-24T12:00:00Z"));
    }

    private record InMemoryOrders(List<Order> orders) implements LoadOrderPort {

        @Override
        public Optional<Order> loadOrder(UUID orderId) {
            return orders.stream()
                    .filter(order -> order.id().equals(orderId))
                    .findFirst();
        }

        @Override
        public List<Order> loadOrders() {
            return orders;
        }
    }
}
