package com.example.hexagonal.order.application.place;

import com.example.hexagonal.order.application.model.OrderView;

public interface PlaceOrderUseCase {

    OrderView placeOrder(PlaceOrderCommand command);
}
