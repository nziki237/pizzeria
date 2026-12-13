package org.pizzeria.models;

import jakarta.persistence.*;
import lombok.*;
import org.pizzeria.enums.OrderStatus;

import java.time.LocalDateTime;
import java.util.List;

@Builder
@Entity
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class PizzaOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Version
    private Long version;
    @Column(nullable = false, unique = true)
    private String code;
    @Column
    @Enumerated(EnumType.STRING)
    private OrderStatus status;
    @Column
    private LocalDateTime orderDate;

   @OneToMany(mappedBy = "pizzaOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> orderItems;

    public void addItem(OrderItem item) {
        orderItems.add(item);
        item.setPizzaOrder(this);
    }

}
