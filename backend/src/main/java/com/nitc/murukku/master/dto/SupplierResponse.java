package com.nitc.murukku.master.dto;

public record SupplierResponse(
    Long id,
    String name,
    String gstin,
    String stateCode,
    String address,
    String phone,
    boolean active
) {}
