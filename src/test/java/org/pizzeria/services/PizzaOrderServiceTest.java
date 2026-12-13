package org.pizzeria.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.pizzeria.dto.OrderRequest;
import org.pizzeria.enums.OrderStatus;
import org.pizzeria.exception.InvalidOrderStateException;
import org.pizzeria.exception.OrderNotFoundException;
import org.pizzeria.models.PizzaOrder;
import org.pizzeria.repositories.PizzaOrderRepository;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PizzaOrderServiceTest {

    @Mock
    private PizzaOrderRepository pizzaOrderRepository;

    @InjectMocks
    private PizzaOrderService pizzaOrderService;

    @Test
    void createOrder() {
        OrderRequest orderRequest = mock(OrderRequest.class);
        when(orderRequest.quantity()).thenReturn(2);
        when(pizzaOrderRepository.save(any(PizzaOrder.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PizzaOrder createdOrder = pizzaOrderService.createOrder(List.of(orderRequest));

        assertEquals(OrderStatus.RECEIVED, createdOrder.getStatus());
        assertNotNull(createdOrder.getOrderDate());
        assertNotNull(createdOrder.getCode());
        assertFalse(createdOrder.getCode().isBlank());

        ArgumentCaptor<PizzaOrder> pizzaOrderCaptor = ArgumentCaptor.forClass(PizzaOrder.class);
        verify(pizzaOrderRepository).save(pizzaOrderCaptor.capture());
        assertSame(createdOrder, pizzaOrderCaptor.getValue());
        verify(orderRequest).pizzaType();
        verify(orderRequest).quantity();
    }

    @Test
    void findPizzaByCode() {
        PizzaOrder expectedOrder = pizzaOrder("ORDER-1", OrderStatus.RECEIVED);
        when(pizzaOrderRepository.findPizzaOrderByCode("ORDER-1")).thenReturn(Optional.of(expectedOrder));

        PizzaOrder actualOrder = pizzaOrderService.findPizzaByCode("ORDER-1");

        assertSame(expectedOrder, actualOrder);
        verify(pizzaOrderRepository).findPizzaOrderByCode("ORDER-1");
    }

    @Test
    void findPizzaByCodeThrowsWhenOrderDoesNotExist() {
        when(pizzaOrderRepository.findPizzaOrderByCode("UNKNOWN")).thenReturn(Optional.empty());

        OrderNotFoundException exception = assertThrows(
                OrderNotFoundException.class,
                () -> pizzaOrderService.findPizzaByCode("UNKNOWN")
        );

        assertEquals("PizzaOrder not found", exception.getMessage());
        verify(pizzaOrderRepository).findPizzaOrderByCode("UNKNOWN");
    }

    @Test
    void findReceivedPizzaOrder() {
        Pageable pageable = Pageable.ofSize(2);
        List<PizzaOrder> expectedOrders = List.of(
                pizzaOrder("ORDER-1", OrderStatus.RECEIVED),
                pizzaOrder("ORDER-2", OrderStatus.RECEIVED)
        );
        when(pizzaOrderRepository.findPizzaOrderByStatusOrderByOrderDateAscIdAsc(OrderStatus.RECEIVED, pageable))
                .thenReturn(expectedOrders);

        List<PizzaOrder> actualOrders = pizzaOrderService.findReceivedPizzaOrder(pageable);

        assertSame(expectedOrders, actualOrders);
        verify(pizzaOrderRepository).findPizzaOrderByStatusOrderByOrderDateAscIdAsc(OrderStatus.RECEIVED, pageable);
    }

    @Test
    void findReceivedPizzaOrderThrowsWhenQueueIsEmpty() {
        Pageable pageable = Pageable.ofSize(1);
        when(pizzaOrderRepository.findPizzaOrderByStatusOrderByOrderDateAscIdAsc(OrderStatus.RECEIVED, pageable))
                .thenReturn(List.of());

        OrderNotFoundException exception = assertThrows(
                OrderNotFoundException.class,
                () -> pizzaOrderService.findReceivedPizzaOrder(pageable)
        );

        assertEquals("No orders in the queue", exception.getMessage());
        verify(pizzaOrderRepository).findPizzaOrderByStatusOrderByOrderDateAscIdAsc(OrderStatus.RECEIVED, pageable);
    }

    @Test
    void hasOrderInProduction() {
        when(pizzaOrderRepository.existsByStatus(OrderStatus.IN_PREPARATION)).thenReturn(true, false);

        assertTrue(pizzaOrderService.hasOrderInProduction());
        assertFalse(pizzaOrderService.hasOrderInProduction());

        verify(pizzaOrderRepository, times(2)).existsByStatus(OrderStatus.IN_PREPARATION);
    }

    @Test
    void findPizzaOrderByStatus() {
        Pageable pageable = Pageable.ofSize(3);
        List<PizzaOrder> expectedOrders = List.of(pizzaOrder("ORDER-1", OrderStatus.READY));
        when(pizzaOrderRepository.findPizzaOrderByStatusOrderByOrderDateAscIdAsc(OrderStatus.READY, pageable))
                .thenReturn(expectedOrders);

        List<PizzaOrder> actualOrders = pizzaOrderService.findPizzaOrderByStatus(OrderStatus.READY, pageable);

        assertSame(expectedOrders, actualOrders);
        verify(pizzaOrderRepository).findPizzaOrderByStatusOrderByOrderDateAscIdAsc(OrderStatus.READY, pageable);
    }

    @Test
    void startOrder() {
        PizzaOrder order = pizzaOrder("ORDER-1", OrderStatus.RECEIVED);
        when(pizzaOrderRepository.findPizzaOrderByCode("ORDER-1")).thenReturn(Optional.of(order));
        when(pizzaOrderRepository.existsByStatus(OrderStatus.IN_PREPARATION)).thenReturn(false);
        when(pizzaOrderRepository.findPizzaOrderByStatusOrderByOrderDateAscIdAsc(OrderStatus.RECEIVED, Pageable.ofSize(1)))
                .thenReturn(List.of(order));

        PizzaOrder startedOrder = pizzaOrderService.startOrder("ORDER-1");

        assertSame(order, startedOrder);
        assertEquals(OrderStatus.IN_PREPARATION, startedOrder.getStatus());
        verify(pizzaOrderRepository).findPizzaOrderByCode("ORDER-1");
        verify(pizzaOrderRepository).existsByStatus(OrderStatus.IN_PREPARATION);
        verify(pizzaOrderRepository).findPizzaOrderByStatusOrderByOrderDateAscIdAsc(OrderStatus.RECEIVED, Pageable.ofSize(1));
    }

    @Test
    void startOrderThrowsWhenOrderIsNotReceived() {
        PizzaOrder order = pizzaOrder("ORDER-1", OrderStatus.READY);
        when(pizzaOrderRepository.findPizzaOrderByCode("ORDER-1")).thenReturn(Optional.of(order));

        InvalidOrderStateException exception = assertThrows(
                InvalidOrderStateException.class,
                () -> pizzaOrderService.startOrder("ORDER-1")
        );

        assertEquals("Order is not in received state", exception.getMessage());
        assertEquals(OrderStatus.READY, order.getStatus());
        verify(pizzaOrderRepository).findPizzaOrderByCode("ORDER-1");
        verify(pizzaOrderRepository, never()).existsByStatus(OrderStatus.IN_PREPARATION);
    }

    @Test
    void startOrderThrowsWhenAnotherOrderIsInProduction() {
        PizzaOrder order = pizzaOrder("ORDER-1", OrderStatus.RECEIVED);
        when(pizzaOrderRepository.findPizzaOrderByCode("ORDER-1")).thenReturn(Optional.of(order));
        when(pizzaOrderRepository.existsByStatus(OrderStatus.IN_PREPARATION)).thenReturn(true);

        InvalidOrderStateException exception = assertThrows(
                InvalidOrderStateException.class,
                () -> pizzaOrderService.startOrder("ORDER-1")
        );

        assertEquals("There is already an order in production", exception.getMessage());
        assertEquals(OrderStatus.RECEIVED, order.getStatus());
        verify(pizzaOrderRepository).findPizzaOrderByCode("ORDER-1");
        verify(pizzaOrderRepository).existsByStatus(OrderStatus.IN_PREPARATION);
        verify(pizzaOrderRepository, never()).findPizzaOrderByStatusOrderByOrderDateAscIdAsc(OrderStatus.RECEIVED, Pageable.ofSize(1));
    }

    @Test
    void startOrderThrowsWhenOrderIsNotNextInQueue() {
        PizzaOrder requestedOrder = pizzaOrder("ORDER-2", OrderStatus.RECEIVED);
        PizzaOrder nextOrder = pizzaOrder("ORDER-1", OrderStatus.RECEIVED);
        when(pizzaOrderRepository.findPizzaOrderByCode("ORDER-2")).thenReturn(Optional.of(requestedOrder));
        when(pizzaOrderRepository.existsByStatus(OrderStatus.IN_PREPARATION)).thenReturn(false);
        when(pizzaOrderRepository.findPizzaOrderByStatusOrderByOrderDateAscIdAsc(OrderStatus.RECEIVED, Pageable.ofSize(1)))
                .thenReturn(List.of(nextOrder));

        InvalidOrderStateException exception = assertThrows(
                InvalidOrderStateException.class,
                () -> pizzaOrderService.startOrder("ORDER-2")
        );

        assertEquals("It is not the next order to start.", exception.getMessage());
        assertEquals(OrderStatus.RECEIVED, requestedOrder.getStatus());
        verify(pizzaOrderRepository).findPizzaOrderByCode("ORDER-2");
        verify(pizzaOrderRepository).existsByStatus(OrderStatus.IN_PREPARATION);
        verify(pizzaOrderRepository).findPizzaOrderByStatusOrderByOrderDateAscIdAsc(OrderStatus.RECEIVED, Pageable.ofSize(1));
    }

    @Test
    void completeOrder() {
        PizzaOrder order = pizzaOrder("ORDER-1", OrderStatus.IN_PREPARATION);
        when(pizzaOrderRepository.findPizzaOrderByCode("ORDER-1")).thenReturn(Optional.of(order));

        PizzaOrder completedOrder = pizzaOrderService.completeOrder("ORDER-1");

        assertSame(order, completedOrder);
        assertEquals(OrderStatus.READY, completedOrder.getStatus());
        verify(pizzaOrderRepository).findPizzaOrderByCode("ORDER-1");
    }

    @Test
    void completeOrderThrowsWhenOrderIsNotInPreparation() {
        PizzaOrder order = pizzaOrder("ORDER-1", OrderStatus.RECEIVED);
        when(pizzaOrderRepository.findPizzaOrderByCode("ORDER-1")).thenReturn(Optional.of(order));

        InvalidOrderStateException exception = assertThrows(
                InvalidOrderStateException.class,
                () -> pizzaOrderService.completeOrder("ORDER-1")
        );

        assertEquals("Order is not in preparation state", exception.getMessage());
        assertEquals(OrderStatus.RECEIVED, order.getStatus());
        verify(pizzaOrderRepository).findPizzaOrderByCode("ORDER-1");
    }

    private static PizzaOrder pizzaOrder(String code, OrderStatus status) {
        PizzaOrder pizzaOrder = PizzaOrder.builder().build();
        pizzaOrder.setCode(code);
        pizzaOrder.setStatus(status);
        pizzaOrder.setOrderDate(LocalDateTime.now());
        return pizzaOrder;
    }
}