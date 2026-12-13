package org.pizzeria.controllers;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.pizzeria.dto.CommonResponse;
import org.pizzeria.dto.OrderRequest;
import org.pizzeria.dto.OrderResponse;
import org.pizzeria.enums.OrderStatus;
import org.pizzeria.models.OrderItem;
import org.pizzeria.models.PizzaOrder;
import org.pizzeria.services.PizzaOrderService;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping(value = "api")
public class OrderController {

    private final PizzaOrderService pizzaOrderService;

    @PostMapping(value = "/orders")
    public ResponseEntity<CommonResponse<OrderResponse>> save(@RequestBody @NotEmpty List<@Valid OrderRequest> orderRequests) {

        PizzaOrder savedOrder = pizzaOrderService.createOrder(orderRequests);
        OrderResponse orderResponse = OrderResponse.from(savedOrder.getCode(),savedOrder.getStatus(),savedOrder.getOrderDate());

        return ResponseEntity.ok(new CommonResponse<>(
                0,
                "order created",
                orderResponse));
    }

    @PostMapping(value = "/orders/{code}/start")
    public ResponseEntity<CommonResponse<OrderResponse>> start(@PathVariable @NotBlank String code) {
        PizzaOrder order = pizzaOrderService.startOrder(code);
        OrderResponse response = OrderResponse.from(order.getCode(), order.getStatus(), order.getOrderDate());
        return ResponseEntity.ok(new CommonResponse<>(0,"order started",response));
    }

    @PostMapping(value = "/orders/{code}/complete")
    public ResponseEntity<CommonResponse<OrderResponse>> completeOrder(@PathVariable @NotBlank String code) {
        PizzaOrder savedOrder = pizzaOrderService.completeOrder(code);
        OrderResponse orderResponse = OrderResponse.from(savedOrder.getCode(), savedOrder.getStatus(), savedOrder.getOrderDate());
        return ResponseEntity.ok(new CommonResponse<>(0,"order completed",orderResponse));
    }

    @SneakyThrows
    @GetMapping(value = "/orders/{code}")
    public ResponseEntity<CommonResponse<OrderResponse>> getOrderStatus(@PathVariable("code") @NotBlank String code) {
        PizzaOrder pizzaOrder = pizzaOrderService.findPizzaByCode(code);

        OrderResponse orderResponse = OrderResponse.from(pizzaOrder.getCode(), pizzaOrder.getStatus(),pizzaOrder.getOrderDate());
        return ResponseEntity.ok(new CommonResponse<>(0,"order status",orderResponse));
    }

    @GetMapping(value = "/orders")
    public ResponseEntity<CommonResponse<List<OrderResponse>>> getPizzaOrders(@RequestParam("status") final OrderStatus status ) {
        List<PizzaOrder> pizzaOrders = pizzaOrderService.findPizzaOrderByStatus(status, PageRequest.of(0,10));
        List<OrderResponse> orderResponses = pizzaOrders.stream()
                .map(pizzaOrder -> OrderResponse.from(pizzaOrder.getCode(), pizzaOrder.getStatus(), pizzaOrder.getOrderDate()))
                .toList();

        return ResponseEntity.ok(new CommonResponse<>(0,"orders",orderResponses));
    }
    @GetMapping(value = "/orders/next")
    public ResponseEntity<CommonResponse<OrderResponse>> getNextOrder() {
        PizzaOrder pizzaOrder = pizzaOrderService.findReceivedPizzaOrder(PageRequest.of(0,1)).getFirst();
        OrderResponse orderResponse = OrderResponse.from(pizzaOrder.getCode(), pizzaOrder.getStatus(), pizzaOrder.getOrderDate());
        return ResponseEntity.ok(new CommonResponse<>(0,"next order",orderResponse));
    }
}
