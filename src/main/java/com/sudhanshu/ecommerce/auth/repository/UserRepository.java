package com.sudhanshu.ecommerce.auth.repository;
import com.sudhanshu.ecommerce.auth.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.*;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {
    Optional <User> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
}
