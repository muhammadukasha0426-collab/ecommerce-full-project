package com.mehraab.ecommerce.repository.product3d;

import com.mehraab.ecommerce.entity.product3d.Product3DModel;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface Product3DModelRepository extends JpaRepository<Product3DModel, Long> {
    List<Product3DModel> findAllByOrderByCreatedAtDesc();
    List<Product3DModel> findAllByProductIdOrderByCreatedAtDesc(Long productId);
}
