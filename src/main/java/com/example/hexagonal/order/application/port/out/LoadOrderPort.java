package com.example.hexagonal.order.application.port.out;

import com.example.hexagonal.order.domain.model.Order;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LoadOrderPort {

    Optional<Order> loadOrder(UUID orderId);

    List<Order> loadOrders();
}
