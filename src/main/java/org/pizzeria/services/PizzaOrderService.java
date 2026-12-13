package org.pizzeria.services;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.pizzeria.exception.InvalidOrderStateException;
import org.pizzeria.exception.OrderNotFoundException;
import org.pizzeria.enums.OrderStatus;
import org.pizzeria.models.PizzaOrder;
import org.pizzeria.repositories.PizzaOrderRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PizzaOrderService {

    private final PizzaOrderRepository pizzaOrderRepository;

    public PizzaOrder save(PizzaOrder pizzaOrder) {
        PizzaOrder pizzaOrderToSave = pizzaOrder.toBuilder()
                .orderDate(LocalDateTime.now())
                .code(UUID.randomUUID().toString())
                .status(OrderStatus.RECEIVED)
                .build();
        return pizzaOrderRepository.save(pizzaOrderToSave);
    }

    @SneakyThrows
    public PizzaOrder findPizzaByCode(String code) {
        Optional<PizzaOrder> pizzaOrder = pizzaOrderRepository.findPizzaOrderByCode(code);
        if(pizzaOrder.isEmpty()) {
            throw new OrderNotFoundException("PizzaOrder not found");
        }
        if(pizzaOrder.get().getStatus() != OrderStatus.IN_PREPARATION){
            //lancio un exception: 404 => l'ordine non è nello stato IN_PREPARAZIONE
            throw new OrderNotFoundException("PizzaOrder not found for code: " + code + ".");
        }
        return pizzaOrder.get();
    }

    @SneakyThrows
    public List<PizzaOrder> findReceivedPizzaOrder(Pageable pageable) {
        List<PizzaOrder> pizzaOrders = pizzaOrderRepository.findPizzaOrderByStatusOrderByOrderDateAsc(OrderStatus.RECEIVED, pageable);
        if(pizzaOrders.isEmpty()){
            //lancio un exception: 404 => nessun ordine è nello stato RECEIVED
            throw new OrderNotFoundException("PizzaOrder not found");
        }
        if(pizzaOrders.getFirst().getStatus() != OrderStatus.RECEIVED){
            throw new InvalidOrderStateException("PizzaOrder not in received status");//409
        }
        return pizzaOrders;
    }

    @Transactional
    public void updateOrderStatus(String code, OrderStatus orderStatus) {
        PizzaOrder pizzaOrder = pizzaOrderRepository.findPizzaOrderByCode(code).orElseThrow(()-> new AssertionError("PizzaOrder not found"));
        pizzaOrder.setStatus(orderStatus);
        pizzaOrderRepository.save(pizzaOrder);
    }

    @Transactional
    public boolean hasOrderInProduction() {
        return pizzaOrderRepository.existsByStatus(OrderStatus.IN_PREPARATION);
    }

    public List<PizzaOrder> findPizzaOrderByStatus(OrderStatus status) {
        return pizzaOrderRepository.findPizzaOrderByStatus(status);
    }

}
