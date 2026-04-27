package com.example.hexagonal.order.application.get;

import com.example.hexagonal.order.application.model.OrderView;

import java.util.List;
import java.util.UUID;

public interface GetOrderQuery {

    OrderView getOrder(UUID orderId);

    List<OrderView> getOrders();
}
