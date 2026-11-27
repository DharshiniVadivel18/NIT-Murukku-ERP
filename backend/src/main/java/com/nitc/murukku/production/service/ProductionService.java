package com.nitc.murukku.production.service;

import com.nitc.murukku.bom.entity.Bom;
import com.nitc.murukku.bom.entity.BomItem;
import com.nitc.murukku.bom.repository.BomRepository;
import com.nitc.murukku.common.exception.AppException;
import com.nitc.murukku.common.pagination.PageResponse;
import com.nitc.murukku.common.util.BigDecimalUtils;
import com.nitc.murukku.inventory.service.InventoryService;
import com.nitc.murukku.master.entity.RawMaterial;
import com.nitc.murukku.master.repository.RawMaterialRepository;
import com.nitc.murukku.production.dto.*;
import com.nitc.murukku.production.entity.ProductionConsumption;
import com.nitc.murukku.production.entity.ProductionRun;
import com.nitc.murukku.production.repository.ProductionRunRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductionService {
    private final ProductionRunRepository runRepository;
    private final BomRepository bomRepository;
    private final RawMaterialRepository rawMaterialRepository;
    private final InventoryService inventoryService;
    private final VarianceService varianceService;

    @Transactional
    public ProductionRunResponse startRun(ProductionRunRequest req, Long creatorId) {
        Bom bom = bomRepository.findById(req.bomId())
            .orElseThrow(() -> AppException.notFound("BOM not found: " + req.bomId()));

        int batches = req.plannedBatches() > 0 ? req.plannedBatches() : 1;
        BigDecimal plannedOutput = bom.getExpectedOutput().multiply(new BigDecimal(batches));

        ProductionRun run = ProductionRun.builder()
            .bom(bom)
            .runDate(req.runDate())
            .plannedBatches(batches)
            .plannedOutput(plannedOutput)
            .status("IN_PROGRESS")
            .createdBy(creatorId)
            .build();

        return mapToResponse(runRepository.save(run));
    }

    @Transactional
    public ProductionRunResponse completeRun(Long runId, ProductionCompleteRequest req, Long actorId) {
        ProductionRun run = runRepository.findById(runId)
            .orElseThrow(() -> AppException.notFound("Production run not found: " + runId));

        if (!"IN_PROGRESS".equalsIgnoreCase(run.getStatus())) {
            throw AppException.badRequest("Run must be IN_PROGRESS to complete. Current: " + run.getStatus());
        }

        run.setGoodOutput(req.goodOutput());
        run.setDamagedOutput(req.damagedOutput() != null ? req.damagedOutput() : BigDecimal.ZERO);

        BigDecimal yieldPct = varianceService.computeYieldPct(run.getGoodOutput(), run.getPlannedOutput());
        run.setYieldPct(yieldPct);
        run.setStatus("COMPLETED");

        Bom bom = run.getBom();
        Map<String, BigDecimal> actualMap = req.actualConsumption().stream()
            .collect(Collectors.toMap(
                e -> e.itemType() + "_" + e.itemId(),
                ConsumptionEntry::actualQty,
                (v1, v2) -> v2
            ));

        List<ProductionConsumption> consumptions = new ArrayList<>();

        for (BomItem bomItem : bom.getItems()) {
            String key = bomItem.getItemType() + "_" + bomItem.getItemId();
            BigDecimal actualQty = actualMap.getOrDefault(key, bomItem.getStandardQty().multiply(new BigDecimal(run.getPlannedBatches())));
            BigDecimal standardQty = bomItem.getStandardQty().multiply(new BigDecimal(run.getPlannedBatches()));

            BigDecimal varPct = varianceService.computeVariancePct(actualQty, standardQty);
            boolean flagged = varianceService.isFlagged(varPct, VarianceService.DEFAULT_THRESHOLD_PCT);

            ProductionConsumption pc = ProductionConsumption.builder()
                .run(run)
                .itemType(bomItem.getItemType())
                .itemId(bomItem.getItemId())
                .unit(bomItem.getUnit())
                .standardQty(BigDecimalUtils.qtyScale(standardQty))
                .actualQty(BigDecimalUtils.qtyScale(actualQty))
                .variancePct(varPct)
                .isFlagged(flagged)
                .build();

            consumptions.add(pc);

            // Post stock issue to inventory ledger (NEGATIVE quantity for consumed raw materials/packaging)
            inventoryService.postTransaction(
                bomItem.getItemType(),
                bomItem.getItemId(),
                bomItem.getUnit().getId(),
                "PRODUCTION_INPUT",
                actualQty.negate(),
                "PRODUCTION_RUN",
                run.getId(),
                run.getRunDate(),
                "Consumed in Production Run #" + run.getId(),
                actorId
            );
        }

        run.setConsumptions(consumptions);

        // Post good finished output to inventory ledger (POSITIVE quantity)
        // Assumption A4: Damaged packets are NOT added to Finished Goods inventory
        if (run.getGoodOutput().compareTo(BigDecimal.ZERO) > 0) {
            inventoryService.postTransaction(
                "FINISHED_GOOD",
                bom.getProduct().getId(),
                bom.getOutputUnit().getId(),
                "PRODUCTION_OUTPUT",
                run.getGoodOutput(),
                "PRODUCTION_RUN",
                run.getId(),
                run.getRunDate(),
                "Output from Production Run #" + run.getId(),
                actorId
            );
        }

        return mapToResponse(runRepository.save(run));
    }

    @Transactional(readOnly = true)
    public ProductionRunResponse getRun(Long id) {
        ProductionRun r = runRepository.findById(id)
            .orElseThrow(() -> AppException.notFound("Production run not found: " + id));
        return mapToResponse(r);
    }

    @Transactional(readOnly = true)
    public PageResponse<ProductionRunResponse> listRuns(LocalDate from, LocalDate to, Pageable pageable) {
        LocalDate start = from != null ? from : LocalDate.now().minusMonths(3);
        LocalDate end = to != null ? to : LocalDate.now();
        return PageResponse.of(runRepository.findByRunDateBetweenOrderByRunDateDesc(start, end, pageable).map(this::mapToResponse));
    }

    public ProductionRunResponse mapToResponse(ProductionRun r) {
        List<ConsumptionResponse> consumptionDtos = r.getConsumptions().stream().map(c -> {
            String name = rawMaterialRepository.findById(c.getItemId())
                .map(RawMaterial::getName).orElse("Unknown Item");
            BigDecimal vQty = c.getActualQty().subtract(c.getStandardQty());
            return new ConsumptionResponse(
                c.getId(), c.getItemType(), c.getItemId(), name,
                c.getUnit().getSymbol(), c.getStandardQty(), c.getActualQty(),
                vQty, c.getVariancePct(), c.isFlagged()
            );
        }).toList();

        boolean yieldFlagged = r.getYieldPct() != null &&
            varianceService.isFlagged(r.getYieldPct(), VarianceService.DEFAULT_THRESHOLD_PCT);

        return new ProductionRunResponse(
            r.getId(),
            r.getBom().getId(),
            r.getBom().getProduct().getId(),
            r.getBom().getProduct().getName(),
            r.getBom().getVersionNumber(),
            r.getRunDate(),
            r.getPlannedBatches(),
            r.getPlannedOutput(),
            r.getGoodOutput(),
            r.getDamagedOutput(),
            r.getYieldPct(),
            yieldFlagged,
            r.getStatus(),
            consumptionDtos,
            r.getCreatedAt()
        );
    }
}
