package com.nitc.murukku.auth.dto;

import java.util.List;

public record TokenResponse(
    String accessToken,
    String refreshToken,
    String tokenType,
    long expiresIn,
    Long userId,
    String username,
    String fullName,
    List<String> roles
) {}
