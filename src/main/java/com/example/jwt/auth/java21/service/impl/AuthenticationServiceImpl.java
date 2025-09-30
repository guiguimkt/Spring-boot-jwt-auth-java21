package com.example.jwt.auth.java21.service.impl;

import com.example.jwt.auth.java21.dto.AuthRequest;
import com.example.jwt.auth.java21.dto.AuthResponse;
import com.example.jwt.auth.java21.dto.RefreshRequest;
import com.example.jwt.auth.java21.dto.RegisterRequest;
import com.example.jwt.auth.java21.model.RefreshToken;
import com.example.jwt.auth.java21.model.Role;
import com.example.jwt.auth.java21.model.User;
import com.example.jwt.auth.java21.repository.UserRepository;
import com.example.jwt.auth.java21.service.AuthenticationService;
import com.example.jwt.auth.java21.service.RefreshTokenService;
import com.example.jwt.auth.java21.util.JwtUtil;
import jakarta.transaction.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.stream.Collectors;


@Service
public class AuthenticationServiceImpl implements AuthenticationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final RefreshTokenService refreshTokenService;

    public AuthenticationServiceImpl(UserRepository userRepository,
                                     PasswordEncoder passwordEncoder,
                                     JwtUtil jwtUtil,
                                     RefreshTokenService refreshTokenService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.refreshTokenService = refreshTokenService;
    }

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Usuário já existe");
        }
        User u = new User();
        u.setUsername(request.getUsername());
        u.setPassword(passwordEncoder.encode(request.getPassword()));
        u.getRoles().add(Role.ROLE_USER);
        userRepository.save(u);

        var roles = u.getRoles().stream().map(Enum::name).collect(Collectors.toSet());
        String access = jwtUtil.generateToken(u.getUsername(), roles);
        RefreshToken rt = refreshTokenService.createRefreshToken(u);
        return new AuthResponse(access, rt.getToken());
    }

    @Override
    public AuthResponse login(AuthRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("Credenciais inválidas"));
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Credenciais inválidas");
        }
        var roles = user.getRoles().stream().map(Enum::name).collect(Collectors.toSet());
        String access = jwtUtil.generateToken(user.getUsername(), roles);
        RefreshToken rt = refreshTokenService.createRefreshToken(user);
        return new AuthResponse(access, rt.getToken());
    }

    @Override
    public AuthResponse refreshToken(RefreshRequest request) {
        RefreshToken rt = refreshTokenService.findByToken(request.getRefreshToken())
                .orElseThrow(() -> new IllegalArgumentException("Refresh token inválido"));

        if (rt.getExpiryDate().isBefore(Instant.now())) {
            refreshTokenService.deleteById(rt.getId());
            throw new IllegalArgumentException("Refresh token expirado");
        }

        User user = rt.getUser();
        var roles = user.getRoles().stream().map(Enum::name).collect(Collectors.toSet());
        String access = jwtUtil.generateToken(user.getUsername(), roles);
        // optionally rotate refresh token
        RefreshToken newRt = refreshTokenService.createRefreshToken(user);
        refreshTokenService.deleteById(rt.getId());
        return new AuthResponse(access, newRt.getToken());
    }
}
