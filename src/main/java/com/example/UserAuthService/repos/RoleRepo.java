package com.example.UserAuthService.repos;

import com.example.UserAuthService.models.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepo extends JpaRepository<Role,Long> {
    Optional<Role> findByValue(String value);
}
