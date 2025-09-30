package com.example.jwt.auth.java21.service.impl;

import com.example.jwt.auth.java21.model.RefreshToken;
import com.example.jwt.auth.java21.model.User;
import com.example.jwt.auth.java21.repository.RefreshTokenRepository;
import com.example.jwt.auth.java21.service.RefreshTokenService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
public class RefreshTokenServiceImpl implements RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final long refreshTokenDurationMs;

    public RefreshTokenServiceImpl(RefreshTokenRepository refreshTokenRepository,
                                   @Value("${jwt.refresh-ms:86400000}") long refreshTokenDurationMs) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.refreshTokenDurationMs = refreshTokenDurationMs;
    }

    @Override
    public RefreshToken createRefreshToken(User user) {
        RefreshToken t = new RefreshToken();
        t.setUser(user);
        t.setExpiryDate(Instant.now().plusMillis(refreshTokenDurationMs));
        t.setToken(UUID.randomUUID().toString());
        return refreshTokenRepository.save(t);
    }

    @Override
    public Optional<RefreshToken> findByToken(String token) {
        return refreshTokenRepository.findByToken(token);
    }

    @Override
    public void deleteById(Long id) {
        refreshTokenRepository.deleteById(id);
    }

    @Override
    public int deleteByUser(User user) {
        return refreshTokenRepository.deleteByUser(user);
    }
}
