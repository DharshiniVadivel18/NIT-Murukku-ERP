package com.nitc.murukku.master.dto;

public record CustomerResponse(
    Long id,
    String name,
    String gstin,
    String stateCode,
    String address,
    String phone,
    String email,
    boolean active
) {}
