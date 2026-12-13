package org.pizzeria.controllers;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.pizzeria.dto.CommonResponse;
import org.pizzeria.dto.OrderRequest;
import org.pizzeria.dto.OrderResponse;
import org.pizzeria.enums.OrderStatus;
import org.pizzeria.models.OrderItem;
import org.pizzeria.models.PizzaOrder;
import org.pizzeria.services.PizzaOrderService;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping(value = "api")
public class OrderController {

    private final PizzaOrderService pizzaOrderService;

    @PostMapping(value = "/orders")
    public ResponseEntity<CommonResponse<OrderResponse>> save(@RequestBody @Valid OrderRequest orderRequest) {

        OrderItem orderItem = OrderItem.builder().pizzaType(orderRequest.pizzaType()).quantity(orderRequest.quantity()).pizzaOrder(null).build();
        PizzaOrder pizzaOrder = PizzaOrder.builder().orderItems(List.of(orderItem)).build();
        PizzaOrder savedOrder = pizzaOrderService.save(pizzaOrder);
        OrderResponse orderResponse = new OrderResponse(savedOrder.getCode(),savedOrder.getStatus(),savedOrder.getOrderDate());

        return ResponseEntity.ok(new CommonResponse<>(
                0,
                "order created",
                orderResponse));
    }

    @PostMapping(value = "/orders/{code}/start")
    public void start(@PathVariable @NotBlank String code) {
        pizzaOrderService.findReceivedPizzaOrder(Pageable.ofSize(1));

        pizzaOrderService.updateOrderStatus(code, OrderStatus.IN_PREPARATION);
    }

    @PostMapping(value = "/orders/{code}/complete")
    public void complete(@PathVariable @NotBlank String code) {

        pizzaOrderService.findPizzaByCode(code);

        pizzaOrderService.updateOrderStatus(code, OrderStatus.READY);
    }

    @SneakyThrows
    @GetMapping(value = "/orders/{code}")
    public ResponseEntity<CommonResponse<OrderResponse>> getOrderStatus(@PathVariable("code") @NotBlank String code) {
        PizzaOrder pizzaOrder = pizzaOrderService.findPizzaByCode(code);

        OrderResponse orderResponse = new OrderResponse(pizzaOrder.getCode(), pizzaOrder.getStatus(),pizzaOrder.getOrderDate());
        return ResponseEntity.ok(new CommonResponse<>(0,"order status",orderResponse));
    }

    @GetMapping(value = "/orders")
    public ResponseEntity<CommonResponse<List<OrderResponse>>> getPizzaOrders(@RequestParam("status") @NotBlank final String status ) {
        List<PizzaOrder> pizzaOrders = pizzaOrderService.findPizzaOrderByStatus(OrderStatus.valueOf(status));
        List<OrderResponse> orderResponses = pizzaOrders.stream()
                .map(pizzaOrder -> new OrderResponse(pizzaOrder.getCode(), pizzaOrder.getStatus(), pizzaOrder.getOrderDate()))
                .toList();

        return ResponseEntity.ok(new CommonResponse<>(0,"orders",orderResponses));
    }
}
