package org.pizzeria.services;

import lombok.RequiredArgsConstructor;
import org.pizzeria.dto.OrderRequest;
import org.pizzeria.exception.InvalidOrderStateException;
import org.pizzeria.exception.OrderNotFoundException;
import org.pizzeria.enums.OrderStatus;
import org.pizzeria.models.OrderItem;
import org.pizzeria.models.PizzaOrder;
import org.pizzeria.repositories.PizzaOrderRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PizzaOrderService {

    private final PizzaOrderRepository pizzaOrderRepository;

    @Transactional
    public PizzaOrder createOrder(List<OrderRequest> orderRequests) {
        List<OrderItem> orderItems = orderRequests.stream().map(orderRequest -> OrderItem.builder().pizzaType(orderRequest.pizzaType()).quantity(orderRequest.quantity()).build()).toList();
        PizzaOrder pizzaOrder = PizzaOrder.builder().build();
        orderItems.forEach(pizzaOrder::addItem);
        pizzaOrder.setOrderDate(LocalDateTime.now());
        pizzaOrder.setCode(UUID.randomUUID().toString());
        pizzaOrder.setStatus(OrderStatus.RECEIVED);
        return pizzaOrderRepository.save(pizzaOrder);
    }

    public PizzaOrder findPizzaByCode(String code) {
        Optional<PizzaOrder> pizzaOrder = pizzaOrderRepository.findPizzaOrderByCode(code);
        if(pizzaOrder.isEmpty()) {
            throw new OrderNotFoundException("PizzaOrder not found");
        }
        return pizzaOrder.get();
    }

    public List<PizzaOrder> findReceivedPizzaOrder(Pageable pageable) {
        List<PizzaOrder> pizzaOrders = pizzaOrderRepository.findPizzaOrderByStatusOrderByOrderDateAscIdAsc(OrderStatus.RECEIVED, pageable);
        if(pizzaOrders.isEmpty()){
            throw new OrderNotFoundException("No orders in the queue");
        }
        return pizzaOrders;
    }

    public boolean hasOrderInProduction() {
        return pizzaOrderRepository.existsByStatus(OrderStatus.IN_PREPARATION);
    }

    public List<PizzaOrder> findPizzaOrderByStatus(OrderStatus status, Pageable pageable) {
        return pizzaOrderRepository.findPizzaOrderByStatusOrderByOrderDateAscIdAsc(status,pageable);
    }

    @Transactional
    public PizzaOrder startOrder(String code) {
        PizzaOrder pizzaOrder = findPizzaByCode(code);
        if(pizzaOrder.getStatus() != OrderStatus.RECEIVED) {
            throw new InvalidOrderStateException("Order is not in received state");
        }
        if(hasOrderInProduction()) {
            throw new InvalidOrderStateException("There is already an order in production");
        }
        PizzaOrder next = findReceivedPizzaOrder(Pageable.ofSize(1)).getFirst();
        if(!Objects.equals(next.getCode(), code)) {
            throw new InvalidOrderStateException("It is not the next order to start.");
        }
        pizzaOrder.setStatus(OrderStatus.IN_PREPARATION);
        return pizzaOrder;
    }

    @Transactional
    public PizzaOrder completeOrder(String code) {
        PizzaOrder pizzaOrder = findPizzaByCode(code);
        if(pizzaOrder.getStatus() != OrderStatus.IN_PREPARATION) {
            throw new InvalidOrderStateException("Order is not in preparation state");
        }
        pizzaOrder.setStatus(OrderStatus.READY);
        return pizzaOrder;
    }

}
