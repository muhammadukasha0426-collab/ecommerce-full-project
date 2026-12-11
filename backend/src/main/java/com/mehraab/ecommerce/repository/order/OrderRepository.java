package com.mehraab.ecommerce.repository.order;

import com.mehraab.ecommerce.entity.order.Order;
import java.math.BigDecimal;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface OrderRepository extends JpaRepository<Order, Long> {
    Page<Order> findAllByStatusOrderByPlacedAtDesc(String status, Pageable pageable);
    Page<Order> findAllByOrderByPlacedAtDesc(Pageable pageable);
    Optional<Order> findById(Long id);

    @Query("select coalesce(sum(o.grandTotal), 0) from Order o where o.status <> 'CANCELLED'")
    BigDecimal sumTotalRevenue();

    long countByStatus(String status);
}
