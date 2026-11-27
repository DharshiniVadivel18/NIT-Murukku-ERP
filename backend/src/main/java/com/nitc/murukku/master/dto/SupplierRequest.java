package com.nitc.murukku.master.dto;

import jakarta.validation.constraints.NotBlank;

public record SupplierRequest(
    @NotBlank String name,
    String gstin,
    String stateCode,
    String address,
    String phone
) {}
