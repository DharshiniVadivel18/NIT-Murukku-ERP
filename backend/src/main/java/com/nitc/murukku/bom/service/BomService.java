package com.nitc.murukku.bom.service;

import com.nitc.murukku.bom.dto.*;
import com.nitc.murukku.bom.entity.Bom;
import com.nitc.murukku.bom.entity.BomItem;
import com.nitc.murukku.bom.repository.BomRepository;
import com.nitc.murukku.common.exception.AppException;
import com.nitc.murukku.master.entity.Product;
import com.nitc.murukku.master.entity.RawMaterial;
import com.nitc.murukku.master.entity.Unit;
import com.nitc.murukku.master.repository.ProductRepository;
import com.nitc.murukku.master.repository.RawMaterialRepository;
import com.nitc.murukku.master.repository.UnitRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BomService {
    private final BomRepository bomRepository;
    private final ProductRepository productRepository;
    private final RawMaterialRepository rawMaterialRepository;
    private final UnitRepository unitRepository;

    @Transactional
    public BomResponse createBom(BomRequest req, Long creatorId) {
        Product product = productRepository.findById(req.productId())
            .orElseThrow(() -> AppException.notFound("Product not found: " + req.productId()));

        Unit outputUnit = unitRepository.findById(req.outputUnitId())
            .orElseThrow(() -> AppException.notFound("Output Unit not found: " + req.outputUnitId()));

        // Deactivate previous active BOM version for this product
        bomRepository.findByProductIdAndIsCurrentTrue(product.getId())
            .ifPresent(prev -> {
                prev.setCurrent(false);
                bomRepository.save(prev);
            });

        int nextVer = bomRepository.getMaxVersionNumber(product.getId()) + 1;

        Bom bom = Bom.builder()
            .product(product)
            .versionNumber(nextVer)
            .batchSize(req.batchSize() > 0 ? req.batchSize() : 1)
            .expectedOutput(req.expectedOutput())
            .outputUnit(outputUnit)
            .isCurrent(true)
            .notes(req.notes())
            .createdBy(creatorId)
            .build();

        List<BomItem> items = new ArrayList<>();
        for (BomItemRequest itemReq : req.items()) {
            Unit itemUnit = unitRepository.findById(itemReq.unitId())
                .orElseThrow(() -> AppException.notFound("Unit not found: " + itemReq.unitId()));

            RawMaterial rm = rawMaterialRepository.findById(itemReq.itemId())
                .orElseThrow(() -> AppException.notFound("Raw Material/Packaging not found: " + itemReq.itemId()));

            // Unit validation check
            if (!rm.getUnit().getType().equalsIgnoreCase(itemUnit.getType())) {
                throw AppException.unprocessable("Incompatible unit type for " + rm.getName() +
                    ". Material is " + rm.getUnit().getType() + " but BOM specifies " + itemUnit.getType());
            }

            items.add(BomItem.builder()
                .bom(bom)
                .itemType(itemReq.itemType())
                .itemId(itemReq.itemId())
                .unit(itemUnit)
                .standardQty(itemReq.standardQty())
                .build());
        }

        bom.setItems(items);
        Bom saved = bomRepository.save(bom);
        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public BomResponse getCurrentBom(Long productId) {
        Bom bom = bomRepository.findByProductIdAndIsCurrentTrue(productId)
            .orElseThrow(() -> AppException.notFound("No active BOM found for product: " + productId));
        return mapToResponse(bom);
    }

    @Transactional(readOnly = true)
    public BomResponse getBom(Long id) {
        Bom bom = bomRepository.findById(id)
            .orElseThrow(() -> AppException.notFound("BOM not found: " + id));
        return mapToResponse(bom);
    }

    @Transactional(readOnly = true)
    public List<BomResponse> listVersions(Long productId) {
        return bomRepository.findByProductIdOrderByVersionNumberDesc(productId).stream()
            .map(this::mapToResponse)
            .toList();
    }

    public BomResponse mapToResponse(Bom b) {
        List<BomItemResponse> itemDtos = b.getItems().stream().map(it -> {
            String name = rawMaterialRepository.findById(it.getItemId())
                .map(RawMaterial::getName).orElse("Unknown Item");
            return new BomItemResponse(
                it.getId(), it.getItemType(), it.getItemId(), name,
                it.getUnit().getSymbol(), it.getStandardQty()
            );
        }).toList();

        return new BomResponse(
            b.getId(),
            b.getProduct().getId(),
            b.getProduct().getSku(),
            b.getProduct().getName(),
            b.getVersionNumber(),
            b.getBatchSize(),
            b.getExpectedOutput(),
            b.getOutputUnit().getSymbol(),
            b.isCurrent(),
            b.getNotes(),
            itemDtos,
            b.getCreatedAt()
        );
    }
}
