package com.example.jwt.auth.java21.repository;

import com.example.jwt.auth.java21.model.RefreshToken;
import com.example.jwt.auth.java21.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    Optional<RefreshToken> findByToken(String token);
    int deleteByUser(User user);
}