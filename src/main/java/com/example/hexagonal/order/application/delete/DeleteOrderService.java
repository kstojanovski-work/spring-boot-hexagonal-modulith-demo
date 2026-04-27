package com.example.hexagonal.order.application.delete;

import com.example.hexagonal.order.application.port.out.DeleteOrderPort;
import com.example.hexagonal.order.application.port.out.LoadOrderPort;
import com.example.hexagonal.order.api.OrderNotFoundException;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class DeleteOrderService implements DeleteOrderUseCase {

    private final LoadOrderPort loadOrderPort;
    private final DeleteOrderPort deleteOrderPort;

    public DeleteOrderService(LoadOrderPort loadOrderPort, DeleteOrderPort deleteOrderPort) {
        this.loadOrderPort = loadOrderPort;
        this.deleteOrderPort = deleteOrderPort;
    }

    @Override
    public void deleteOrder(UUID orderId) {
        if (loadOrderPort.loadOrder(orderId).isEmpty()) {
            throw new OrderNotFoundException(orderId);
        }

        deleteOrderPort.deleteOrder(orderId);
    }
}
