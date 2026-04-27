package com.example.hexagonal.order.application.delete;

import java.util.UUID;

public interface DeleteOrderUseCase {

    void deleteOrder(UUID orderId);
}
