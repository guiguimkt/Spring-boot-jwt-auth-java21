package com.example.jwt.auth.java21.service;

import com.example.jwt.auth.java21.model.RefreshToken;
import com.example.jwt.auth.java21.model.User;

import java.util.Optional;

public interface RefreshTokenService {
    RefreshToken createRefreshToken(User user);
    Optional<RefreshToken> findByToken(String token);
    void deleteById(Long id);
    int deleteByUser(User user);
}