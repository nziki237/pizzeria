package org.pizzeria.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import org.pizzeria.enums.OrderStatus;
import org.pizzeria.models.PizzaOrder;

import java.time.LocalDateTime;

public record OrderResponse(
        String code,
        OrderStatus orderStatus,
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy HH:mm:ss")
        LocalDateTime orderDate) {
        public static OrderResponse from(PizzaOrder pizzaOrder) {
                return new OrderResponse(pizzaOrder.getCode(), pizzaOrder.getStatus(), pizzaOrder.getOrderDate());
        }
}
