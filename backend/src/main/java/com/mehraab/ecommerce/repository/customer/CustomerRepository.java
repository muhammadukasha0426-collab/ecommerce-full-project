package com.mehraab.ecommerce.repository.customer;

import com.mehraab.ecommerce.entity.customer.Customer;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CustomerRepository extends JpaRepository<Customer, Long>, JpaSpecificationExecutor<Customer> {

    @EntityGraph(attributePaths = "user")
    Optional<Customer> findByUserIdAndDeletedAtIsNull(Long userId);

    @EntityGraph(attributePaths = "user")
    Optional<Customer> findByIdAndDeletedAtIsNull(Long id);
}
