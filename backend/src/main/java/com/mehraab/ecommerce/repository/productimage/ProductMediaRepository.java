package com.mehraab.ecommerce.repository.productimage;

import com.mehraab.ecommerce.entity.productimage.ProductMedia;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductMediaRepository extends JpaRepository<ProductMedia, Long> {
    List<ProductMedia> findAllByProductIdOrderBySortOrderAscIdAsc(Long productId);
}
