package com.sudhanshu.ecommerce.auth.repository;
import com.sudhanshu.ecommerce.auth.domain.RefreshToken;
import com.sudhanshu.ecommerce.auth.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, UUID> {
    Optional <RefreshToken> findByUserAndTokenHash(User user, String tokenHash);
    void deleteByUser(User user);
}
