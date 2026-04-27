package com.example.hexagonal.order.application.get;

import com.example.hexagonal.order.application.model.OrderView;
import com.example.hexagonal.order.application.port.out.LoadOrderPort;
import com.example.hexagonal.order.api.OrderNotFoundException;
import com.example.hexagonal.order.domain.model.Order;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
public class GetOrderService implements GetOrderQuery {

    private final LoadOrderPort loadOrderPort;

    public GetOrderService(LoadOrderPort loadOrderPort) {
        this.loadOrderPort = loadOrderPort;
    }

    @Override
    public OrderView getOrder(UUID orderId) {
        return loadOrderPort.loadOrder(orderId)
                .map(OrderView::from)
                .orElseThrow(() -> new OrderNotFoundException(orderId));
    }

    @Override
    public List<OrderView> getOrders() {
        return loadOrderPort.loadOrders().stream()
                .sorted(Comparator.comparing(Order::placedAt).reversed())
                .map(OrderView::from)
                .toList();
    }
}
