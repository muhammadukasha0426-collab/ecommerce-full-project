package com.mehraab.ecommerce.repository.coupon;

import com.mehraab.ecommerce.entity.coupon.Coupon;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CouponRepository extends JpaRepository<Coupon, Long> {
    List<Coupon> findAllByDeletedAtIsNullOrderByCreatedAtDesc();
    Optional<Coupon> findByIdAndDeletedAtIsNull(Long id);
    boolean existsByCodeIgnoreCaseAndDeletedAtIsNull(String code);
}
