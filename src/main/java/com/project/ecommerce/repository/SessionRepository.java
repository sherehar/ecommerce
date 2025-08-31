package com.project.ecommerce.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.project.ecommerce.model.SessionToken;

public interface SessionRepository extends JpaRepository<SessionToken, Long> {
    Optional<SessionToken> findByToken(String token);
    long deleteByToken(String token);

}
