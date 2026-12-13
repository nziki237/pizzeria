package org.pizzeria;

import org.junit.jupiter.api.Test;
import org.pizzeria.enums.OrderStatus;
import org.pizzeria.models.PizzaOrder;
import org.pizzeria.repositories.PizzaOrderRepository;
import org.pizzeria.services.PizzaOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class OrderServicesTest extends PizzeriaApplicationTests {

    @Autowired
    private PizzaOrderService pizzaOrderService;

    @MockBean
    private PizzaOrderRepository pizzaOrderRepository;


    @Test
    void findPizzaByCodeShouldReturnPizzaOrder() {
        PizzaOrder pizzaOrder = pizzaOrder();
        when(pizzaOrderRepository.findPizzaOrderByCode("order-code")).thenReturn(Optional.ofNullable(pizzaOrder));

        PizzaOrder result = pizzaOrderService.findPizzaByCode("order-code");

        assertThat(result).isSameAs(pizzaOrder);
    }

    @Test
    void findReceivedPizzaOrderShouldReturnReceivedOrdersOrderedByDate() {
        Pageable pageable = PageRequest.of(0, 10);
        PizzaOrder pizzaOrder = pizzaOrder();

        when(pizzaOrderRepository.findPizzaOrderByStatusOrderByOrderDateAscIdAsc(OrderStatus.RECEIVED, pageable))
                .thenReturn(List.of(pizzaOrder));

        List<PizzaOrder> result = pizzaOrderService.findReceivedPizzaOrder(pageable);

        assertThat(result).containsExactly(pizzaOrder);
    }

    @Test
    void hasOrderInProductionShouldReturnTrueWhenThereAreOrdersInPreparation() {
        when(pizzaOrderRepository.findPizzaOrderByStatus(OrderStatus.IN_PREPARATION))
                .thenReturn(List.of(pizzaOrder()));

        boolean result = pizzaOrderService.hasOrderInProduction();

        assertThat(result).isTrue();
    }

    @Test
    void hasOrderInProductionShouldReturnFalseWhenThereAreNoOrdersInPreparation() {
        when(pizzaOrderRepository.findPizzaOrderByStatus(OrderStatus.IN_PREPARATION))
                .thenReturn(List.of());

        boolean result = pizzaOrderService.hasOrderInProduction();

        assertThat(result).isFalse();
    }

    @Test
    void findPizzaOrderByStatusShouldReturnOrdersWithGivenStatus() {
        PizzaOrder pizzaOrder = pizzaOrder();

        when(pizzaOrderRepository.findPizzaOrderByStatus(OrderStatus.RECEIVED))
                .thenReturn(List.of(pizzaOrder));

        List<PizzaOrder> result = pizzaOrderService.findPizzaOrderByStatus(OrderStatus.RECEIVED, PageRequest.of(0, 10));

        assertThat(result).containsExactly(pizzaOrder);
    }

    private PizzaOrder pizzaOrder() {
        return PizzaOrder.builder()
                .code("order-code")
                .orderDate(LocalDateTime.now())
                .status(OrderStatus.RECEIVED)
                .build();
    }
}