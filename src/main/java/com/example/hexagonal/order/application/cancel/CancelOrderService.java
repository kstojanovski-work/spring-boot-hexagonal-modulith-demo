package com.example.hexagonal.order.application.cancel;

import com.example.hexagonal.order.application.model.OrderView;
import com.example.hexagonal.order.application.port.out.LoadOrderPort;
import com.example.hexagonal.order.application.port.out.SaveOrderPort;
import com.example.hexagonal.order.api.OrderNotFoundException;
import com.example.hexagonal.order.domain.model.Order;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class CancelOrderService implements CancelOrderUseCase {

    private final LoadOrderPort loadOrderPort;
    private final SaveOrderPort saveOrderPort;

    public CancelOrderService(LoadOrderPort loadOrderPort, SaveOrderPort saveOrderPort) {
        this.loadOrderPort = loadOrderPort;
        this.saveOrderPort = saveOrderPort;
    }

    @Override
    public OrderView cancelOrder(UUID orderId) {
        Order order = loadOrderPort.loadOrder(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));

        return OrderView.from(saveOrderPort.saveOrder(order.cancel()));
    }
}
