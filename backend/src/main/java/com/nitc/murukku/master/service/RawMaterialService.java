package com.nitc.murukku.master.service;

import com.nitc.murukku.common.exception.AppException;
import com.nitc.murukku.common.pagination.PageResponse;
import com.nitc.murukku.master.dto.RawMaterialRequest;
import com.nitc.murukku.master.dto.RawMaterialResponse;
import com.nitc.murukku.master.entity.RawMaterial;
import com.nitc.murukku.master.entity.Unit;
import com.nitc.murukku.master.repository.RawMaterialRepository;
import com.nitc.murukku.master.repository.UnitRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RawMaterialService {
    private final RawMaterialRepository rawMaterialRepository;
    private final UnitRepository unitRepository;

    @Transactional
    public RawMaterialResponse createRawMaterial(RawMaterialRequest req) {
        if (rawMaterialRepository.existsBySku(req.sku())) {
            throw AppException.conflict("SKU already exists: " + req.sku());
        }
        Unit u = unitRepository.findById(req.unitId())
            .orElseThrow(() -> AppException.notFound("Unit not found: " + req.unitId()));

        RawMaterial rm = RawMaterial.builder()
            .name(req.name())
            .sku(req.sku())
            .unit(u)
            .materialType(req.materialType())
            .reorderLevel(req.reorderLevel())
            .standardCost(req.standardCost())
            .active(true)
            .build();

        return mapToResponse(rawMaterialRepository.save(rm));
    }

    @Transactional(readOnly = true)
    public RawMaterialResponse getRawMaterial(Long id) {
        RawMaterial rm = rawMaterialRepository.findById(id)
            .orElseThrow(() -> AppException.notFound("Material not found: " + id));
        return mapToResponse(rm);
    }

    @Transactional(readOnly = true)
    public PageResponse<RawMaterialResponse> listRawMaterials(String materialType, Pageable pageable) {
        if (materialType != null && !materialType.isBlank()) {
            return PageResponse.of(rawMaterialRepository.findByMaterialTypeAndActiveTrue(materialType, pageable).map(this::mapToResponse));
        }
        return PageResponse.of(rawMaterialRepository.findByActiveTrue(pageable).map(this::mapToResponse));
    }

    public RawMaterialResponse mapToResponse(RawMaterial rm) {
        return new RawMaterialResponse(
            rm.getId(), rm.getName(), rm.getSku(), rm.getUnit().getId(),
            rm.getUnit().getSymbol(), rm.getMaterialType(), rm.getReorderLevel(),
            rm.getStandardCost(), rm.isActive()
        );
    }
}
