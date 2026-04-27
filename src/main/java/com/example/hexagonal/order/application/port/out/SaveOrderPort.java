package com.example.hexagonal.order.application.port.out;

import com.example.hexagonal.order.domain.model.Order;

public interface SaveOrderPort {

    Order saveOrder(Order order);
}
