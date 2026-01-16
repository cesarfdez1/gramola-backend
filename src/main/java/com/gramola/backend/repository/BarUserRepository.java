package com.gramola.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.gramola.backend.domain.BarUser;

import java.util.Optional;

public interface BarUserRepository extends JpaRepository<BarUser, Long> {
    Optional<BarUser> findByEmail(String email);
    boolean existsByEmail(String email);
}
