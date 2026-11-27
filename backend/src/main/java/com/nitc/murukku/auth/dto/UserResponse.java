package com.nitc.murukku.auth.dto;

import java.time.Instant;
import java.util.List;

public record UserResponse(
    Long id,
    String username,
    String email,
    String fullName,
    boolean active,
    List<String> roles,
    Instant createdAt
) {}
