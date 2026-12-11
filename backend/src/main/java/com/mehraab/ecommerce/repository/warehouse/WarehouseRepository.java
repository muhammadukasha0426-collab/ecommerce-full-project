package com.mehraab.ecommerce.repository.warehouse;

import com.mehraab.ecommerce.entity.warehouse.Warehouse;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WarehouseRepository extends JpaRepository<Warehouse, Long> {
    List<Warehouse> findAllByDeletedAtIsNullOrderByPriorityAscNameAsc();
    Optional<Warehouse> findByIdAndDeletedAtIsNull(Long id);
    boolean existsByCodeIgnoreCase(String code);
}
