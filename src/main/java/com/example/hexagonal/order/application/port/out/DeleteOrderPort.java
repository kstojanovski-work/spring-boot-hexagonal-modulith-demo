package com.example.hexagonal.order.application.port.out;

import java.util.UUID;

public interface DeleteOrderPort {

    void deleteOrder(UUID orderId);
}
