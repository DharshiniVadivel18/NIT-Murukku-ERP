package com.nitc.murukku.master.service;

import com.nitc.murukku.common.exception.AppException;
import com.nitc.murukku.common.pagination.PageResponse;
import com.nitc.murukku.master.dto.SupplierRequest;
import com.nitc.murukku.master.dto.SupplierResponse;
import com.nitc.murukku.master.entity.Supplier;
import com.nitc.murukku.master.repository.SupplierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SupplierService {
    private final SupplierRepository supplierRepository;

    @Transactional
    public SupplierResponse createSupplier(SupplierRequest req) {
        Supplier s = Supplier.builder()
            .name(req.name())
            .gstin(req.gstin())
            .stateCode(req.stateCode())
            .address(req.address())
            .phone(req.phone())
            .active(true)
            .build();
        return mapToResponse(supplierRepository.save(s));
    }

    @Transactional(readOnly = true)
    public SupplierResponse getSupplier(Long id) {
        Supplier s = supplierRepository.findById(id)
            .orElseThrow(() -> AppException.notFound("Supplier not found: " + id));
        return mapToResponse(s);
    }

    @Transactional(readOnly = true)
    public PageResponse<SupplierResponse> listSuppliers(Pageable pageable) {
        return PageResponse.of(supplierRepository.findByActiveTrue(pageable).map(this::mapToResponse));
    }

    public SupplierResponse mapToResponse(Supplier s) {
        return new SupplierResponse(
            s.getId(), s.getName(), s.getGstin(), s.getStateCode(), s.getAddress(), s.getPhone(), s.isActive()
        );
    }
}
