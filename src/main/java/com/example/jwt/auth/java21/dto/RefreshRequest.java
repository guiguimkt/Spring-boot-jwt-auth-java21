package com.example.jwt.auth.java21.dto;

import jakarta.*;

public class RefreshRequest {
    @NotBlank(message = "refreshToken não pode ser vazio")
    private String refreshToken;
    public String getRefreshToken() { return refreshToken; }
    public void setRefreshToken(String refreshToken) { this.refreshToken = refreshToken; }
}
