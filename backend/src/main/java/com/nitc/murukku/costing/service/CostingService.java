package com.nitc.murukku.costing.service;

import com.nitc.murukku.common.exception.AppException;
import com.nitc.murukku.common.util.BigDecimalUtils;
import com.nitc.murukku.costing.dto.CostCalculationRequest;
import com.nitc.murukku.costing.dto.ProductionCostResponse;
import com.nitc.murukku.costing.entity.ProductionCost;
import com.nitc.murukku.costing.repository.ProductionCostRepository;
import com.nitc.murukku.master.entity.RawMaterial;
import com.nitc.murukku.master.repository.RawMaterialRepository;
import com.nitc.murukku.production.entity.ProductionConsumption;
import com.nitc.murukku.production.entity.ProductionRun;
import com.nitc.murukku.production.repository.ProductionRunRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
public class CostingService {
    private final ProductionCostRepository costRepository;
    private final ProductionRunRepository runRepository;
    private final RawMaterialRepository rawMaterialRepository;
    private final CostSettingsService costSettingsService;

    @Transactional
    public ProductionCostResponse calculateRunCost(CostCalculationRequest req) {
        ProductionRun run = runRepository.findById(req.runId())
            .orElseThrow(() -> AppException.notFound("Production run not found: " + req.runId()));

        BigDecimal rmCost = BigDecimal.ZERO;
        BigDecimal pkgCost = BigDecimal.ZERO;

        for (ProductionConsumption c : run.getConsumptions()) {
            RawMaterial rm = rawMaterialRepository.findById(c.getItemId())
                .orElse(null);
            BigDecimal rate = (rm != null && rm.getStandardCost() != null)
                ? rm.getStandardCost()
                : BigDecimal.ZERO;

            BigDecimal itemCost = c.getActualQty().multiply(rate).setScale(2, RoundingMode.HALF_UP);
            if ("PACKAGING".equalsIgnoreCase(c.getItemType())) {
                pkgCost = pkgCost.add(itemCost);
            } else {
                rmCost = rmCost.add(itemCost);
            }
        }

        BigDecimal labour = req.labourCost() != null ? req.labourCost() : BigDecimal.ZERO;
        BigDecimal energy = req.energyCost() != null ? req.energyCost() : BigDecimal.ZERO;
        BigDecimal totalCost = rmCost.add(pkgCost).add(labour).add(energy);

        BigDecimal goodOutput = run.getGoodOutput() != null && run.getGoodOutput().compareTo(BigDecimal.ZERO) > 0
            ? run.getGoodOutput()
            : run.getPlannedOutput();

        BigDecimal costPerGoodPkt = totalCost.divide(goodOutput, 4, RoundingMode.HALF_UP);

        BigDecimal sellingPrice = costSettingsService.getDecimal("DEFAULT_SELLING_PRICE_PER_PKT", new BigDecimal("50.00"));
        BigDecimal profitPerPkt = sellingPrice.subtract(costPerGoodPkt).setScale(4, RoundingMode.HALF_UP);

        BigDecimal marginPct = sellingPrice.compareTo(BigDecimal.ZERO) > 0
            ? profitPerPkt.multiply(new BigDecimal(100)).divide(sellingPrice, 4, RoundingMode.HALF_UP)
            : BigDecimal.ZERO;

        ProductionCost cost = costRepository.findByRunId(run.getId())
            .orElseGet(() -> ProductionCost.builder().run(run).build());

        cost.setRawMaterialCost(BigDecimalUtils.moneyScale(rmCost));
        cost.setPackagingCost(BigDecimalUtils.moneyScale(pkgCost));
        cost.setLabourCost(BigDecimalUtils.moneyScale(labour));
        cost.setEnergyCost(BigDecimalUtils.moneyScale(energy));
        cost.setTotalCost(BigDecimalUtils.moneyScale(totalCost));
        cost.setGoodOutput(goodOutput);
        cost.setCostPerGoodPacket(costPerGoodPkt);
        cost.setSellingPricePerPacket(sellingPrice);
        cost.setProfitPerPacket(profitPerPkt);
        cost.setMarginPct(marginPct);

        return mapToResponse(costRepository.save(cost));
    }

    @Transactional(readOnly = true)
    public ProductionCostResponse getRunCost(Long runId) {
        return costRepository.findByRunId(runId)
            .map(this::mapToResponse)
            .orElseGet(() -> calculateRunCost(new CostCalculationRequest(runId, BigDecimal.ZERO, BigDecimal.ZERO)));
    }

    private ProductionCostResponse mapToResponse(ProductionCost c) {
        return new ProductionCostResponse(
            c.getId(),
            c.getRun().getId(),
            c.getRun().getBom().getProduct().getName(),
            c.getRun().getRunDate(),
            c.getRawMaterialCost(),
            c.getPackagingCost(),
            c.getLabourCost(),
            c.getEnergyCost(),
            c.getTotalCost(),
            c.getGoodOutput(),
            c.getCostPerGoodPacket(),
            c.getSellingPricePerPacket(),
            c.getProfitPerPacket(),
            c.getMarginPct()
        );
    }
}
