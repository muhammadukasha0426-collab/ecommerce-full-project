package com.mehraab.ecommerce.repository.category;

import com.mehraab.ecommerce.entity.category.Category;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    List<Category> findAllByDeletedAtIsNullOrderBySortOrderAscNameAsc();
    Optional<Category> findByIdAndDeletedAtIsNull(Long id);
    boolean existsBySlugIgnoreCaseAndDeletedAtIsNull(String slug);
}
