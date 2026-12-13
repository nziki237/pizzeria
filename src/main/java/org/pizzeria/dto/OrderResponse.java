package org.pizzeria.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import org.pizzeria.enums.OrderStatus;

import java.time.LocalDateTime;

public record OrderResponse(
        String code,
        OrderStatus orderStatus,
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy hh:mm:ss")
        LocalDateTime orderDate) {
}
