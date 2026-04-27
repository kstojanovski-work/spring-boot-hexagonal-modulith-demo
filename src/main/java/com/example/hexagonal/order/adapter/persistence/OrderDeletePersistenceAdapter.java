package com.example.hexagonal.order.adapter.persistence;

import com.example.hexagonal.order.adapter.persistence.jpa.SpringDataOrderRepository;
import com.example.hexagonal.order.application.port.out.DeleteOrderPort;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.UUID;

@Component
class OrderDeletePersistenceAdapter implements DeleteOrderPort {

    private final SpringDataOrderRepository repository;

    OrderDeletePersistenceAdapter(SpringDataOrderRepository repository) {
        this.repository = repository;
    }

    @Override
    public void deleteOrder(UUID orderId) {
        repository.deleteById(Objects.requireNonNull(orderId, "orderId must not be null"));
    }
}
