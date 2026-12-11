package com.mehraab.ecommerce.repository.auth;

import com.mehraab.ecommerce.entity.auth.AccountActivationToken;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountActivationTokenRepository extends JpaRepository<AccountActivationToken, Long> {

    @EntityGraph(attributePaths = "user")
    Optional<AccountActivationToken> findByTokenHash(String tokenHash);
}
