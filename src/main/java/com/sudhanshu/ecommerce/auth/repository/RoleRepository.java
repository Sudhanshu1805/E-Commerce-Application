package com.sudhanshu.ecommerce.auth.repository;
import com.sudhanshu.ecommerce.auth.domain.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface RoleRepository extends JpaRepository <Role, Integer>{
    Optional <Role> findByNameIgnoreCase(String name);
    boolean existsByNameIgnoreCase(String name);
}
