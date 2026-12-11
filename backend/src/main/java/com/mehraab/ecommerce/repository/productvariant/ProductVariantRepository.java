package com.mehraab.ecommerce.repository.productvariant;

import com.mehraab.ecommerce.entity.productvariant.ProductVariant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductVariantRepository extends JpaRepository<ProductVariant, Long> {
    List<ProductVariant> findAllByProductIdAndDeletedAtIsNullOrderBySortOrderAscIdAsc(Long productId);
    Optional<ProductVariant> findByIdAndDeletedAtIsNull(Long id);
    boolean existsByProductIdAndColorIdAndDeletedAtIsNull(Long productId, Long colorId);
}
