package com.mehraab.ecommerce.repository.orderitem;

import com.mehraab.ecommerce.entity.orderitem.OrderItem;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    List<OrderItem> findAllByOrderId(Long orderId);
}
