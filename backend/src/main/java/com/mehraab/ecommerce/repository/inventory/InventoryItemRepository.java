package com.mehraab.ecommerce.repository.inventory;

import com.mehraab.ecommerce.entity.inventory.InventoryItem;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface InventoryItemRepository extends JpaRepository<InventoryItem, Long> {

    @EntityGraph(attributePaths = {"warehouse", "variantSize", "variantSize.size", "variantSize.variant", "variantSize.variant.product"})
    Page<InventoryItem> findAll(Pageable pageable);

    Optional<InventoryItem> findByWarehouseIdAndVariantSizeId(Long warehouseId, Long variantSizeId);

    @EntityGraph(attributePaths = {"warehouse", "variantSize", "variantSize.size", "variantSize.variant", "variantSize.variant.product"})
    @Query("select i from InventoryItem i where (i.quantityOnHand - i.quantityReserved) <= i.lowStockThreshold")
    List<InventoryItem> findLowStockItems();
}
