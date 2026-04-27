package com.example.hexagonal.order.application.cancel;

import com.example.hexagonal.order.application.model.OrderView;

import java.util.UUID;

public interface CancelOrderUseCase {

    OrderView cancelOrder(UUID orderId);
}
