package com.mehraab.ecommerce.repository.productvariant;

import com.mehraab.ecommerce.entity.productvariant.Color;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ColorRepository extends JpaRepository<Color, Long> {
    List<Color> findAllByOrderByNameAsc();
    Optional<Color> findByNameIgnoreCaseAndHexCodeIgnoreCase(String name, String hexCode);
}
