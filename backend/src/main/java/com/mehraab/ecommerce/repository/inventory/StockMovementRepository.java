package com.mehraab.ecommerce.repository.inventory;

import com.mehraab.ecommerce.entity.inventory.StockMovement;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockMovementRepository extends JpaRepository<StockMovement, Long> {
    List<StockMovement> findAllByInventoryItemIdOrderByCreatedAtDesc(Long inventoryItemId);
    List<StockMovement> findTop50ByOrderByCreatedAtDesc();
}
