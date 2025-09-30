package com.example.jwt.auth.java21.service;

import com.example.jwt.auth.java21.dto.AuthRequest;
import com.example.jwt.auth.java21.dto.AuthResponse;
import com.example.jwt.auth.java21.dto.RefreshRequest;
import com.example.jwt.auth.java21.dto.RegisterRequest;

public interface AuthenticationService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(AuthRequest request);
    AuthResponse refreshToken(RefreshRequest request);
}
