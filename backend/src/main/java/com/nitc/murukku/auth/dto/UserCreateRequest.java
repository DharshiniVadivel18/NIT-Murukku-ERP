package com.nitc.murukku.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public record UserCreateRequest(
    @NotBlank String username,
    @NotBlank @Email String email,
    @NotBlank @Size(min = 6, message = "Password must be at least 6 characters") String password,
    @NotBlank String fullName,
    @NotEmpty List<String> roles
) {}
