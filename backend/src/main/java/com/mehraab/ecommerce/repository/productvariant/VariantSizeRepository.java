package com.mehraab.ecommerce.repository.productvariant;

import com.mehraab.ecommerce.entity.productvariant.VariantSize;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VariantSizeRepository extends JpaRepository<VariantSize, Long> {
    @EntityGraph(attributePaths = {"size"})
    List<VariantSize> findAllByVariantIdOrderByIdAsc(Long variantId);
    boolean existsBySkuIgnoreCase(String sku);
}
