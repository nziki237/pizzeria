package org.pizzeria.models;

import jakarta.persistence.*;
import lombok.*;
import org.pizzeria.enums.OrderStatus;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Builder(toBuilder = true)
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class PizzaOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column
    private String code;
    @Column
    @Enumerated(EnumType.STRING)
    private OrderStatus status;
    @Column
    private LocalDateTime orderDate;

    @OneToMany(mappedBy = "pizzaOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> orderItems;

}
