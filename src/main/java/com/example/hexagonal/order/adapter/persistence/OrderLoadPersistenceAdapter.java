package com.example.hexagonal.order.adapter.persistence;

import com.example.hexagonal.order.application.port.out.LoadOrderPort;
import com.example.hexagonal.order.adapter.persistence.jpa.SpringDataOrderRepository;
import com.example.hexagonal.order.domain.model.Order;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Component
class OrderLoadPersistenceAdapter implements LoadOrderPort {

    private final SpringDataOrderRepository repository;
    private final OrderJpaMapper mapper;

    OrderLoadPersistenceAdapter(SpringDataOrderRepository repository, OrderJpaMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Optional<Order> loadOrder(UUID orderId) {
        return repository.findById(Objects.requireNonNull(orderId, "orderId must not be null"))
                .map(mapper::toDomain);
    }

    @Override
    public List<Order> loadOrders() {
        return repository.findAll().stream()
                .map(mapper::toDomain)
                .toList();
    }
}
