package com.nexora.edushild.repository;

import com.nexora.edushild.model.LoginCode;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Optional;

public interface LoginCodeRepository extends JpaRepository<LoginCode, Long> {
    Optional<LoginCode> findTopByEmailAndConsumedFalseOrderByCreatedAtDesc(String email);
    boolean existsByEmailAndCreatedAtAfter(String email, Instant after);
    void deleteByEmail(String email);
    void deleteByExpiresAtBefore(Instant before);
}
