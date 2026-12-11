package com.mehraab.ecommerce.repository.brand;

import com.mehraab.ecommerce.entity.brand.Brand;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BrandRepository extends JpaRepository<Brand, Long> {
    List<Brand> findAllByDeletedAtIsNullOrderByNameAsc();
    Optional<Brand> findByIdAndDeletedAtIsNull(Long id);
    boolean existsBySlugIgnoreCaseAndDeletedAtIsNull(String slug);
}
