package com.nitc.murukku.master.dto;

import jakarta.validation.constraints.NotBlank;

public record CustomerRequest(
    @NotBlank String name,
    String gstin,
    @NotBlank String stateCode,
    String address,
    String phone,
    String email
) {}
