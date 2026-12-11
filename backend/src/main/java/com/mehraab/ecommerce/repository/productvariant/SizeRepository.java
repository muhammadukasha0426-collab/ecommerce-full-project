package com.mehraab.ecommerce.repository.productvariant;

import com.mehraab.ecommerce.entity.productvariant.Size;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SizeRepository extends JpaRepository<Size, Long> {
    List<Size> findAllByOrderBySortOrderAsc();
    Optional<Size> findByCodeIgnoreCase(String code);
}
