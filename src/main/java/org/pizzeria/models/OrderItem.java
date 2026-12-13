package org.pizzeria.models;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Builder
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class OrderItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column
    private String pizzaType;
    @Column
    private int quantity;

    @ManyToOne(fetch = FetchType.LAZY)
    private PizzaOrder pizzaOrder;
}
