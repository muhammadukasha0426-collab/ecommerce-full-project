package com.mehraab.ecommerce.repository.product;

import com.mehraab.ecommerce.entity.product.Product;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {
    @EntityGraph(attributePaths = {"category", "brand"})
    Optional<Product> findByIdAndDeletedAtIsNull(Long id);
    boolean existsBySlugIgnoreCaseAndDeletedAtIsNull(String slug);
}
