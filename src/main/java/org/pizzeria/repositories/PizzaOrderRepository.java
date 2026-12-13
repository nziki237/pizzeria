package org.pizzeria.repositories;


import org.pizzeria.enums.OrderStatus;
import org.pizzeria.models.PizzaOrder;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PizzaOrderRepository extends JpaRepository<PizzaOrder, Long> {
    Optional<PizzaOrder> findPizzaOrderByCode(String code);

    List<PizzaOrder> findPizzaOrderByStatusOrderByOrderDateAscIdAsc(OrderStatus status, Pageable pageable);

    List<PizzaOrder> findPizzaOrderByStatus(OrderStatus status);

    boolean existsByStatus(OrderStatus status);
}
