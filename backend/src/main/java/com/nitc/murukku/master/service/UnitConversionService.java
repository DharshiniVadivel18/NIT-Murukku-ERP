package com.nitc.murukku.master.service;

import com.nitc.murukku.common.exception.AppException;
import com.nitc.murukku.master.entity.Unit;
import com.nitc.murukku.master.entity.UnitConversion;
import com.nitc.murukku.master.repository.UnitConversionRepository;
import com.nitc.murukku.master.repository.UnitRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class UnitConversionService {
    private final UnitRepository unitRepository;
    private final UnitConversionRepository conversionRepository;

    public BigDecimal convert(BigDecimal qty, Long fromUnitId, Long toUnitId) {
        if (qty == null) return BigDecimal.ZERO;
        if (Objects.equals(fromUnitId, toUnitId)) {
            return qty;
        }

        Unit fromUnit = unitRepository.findById(fromUnitId)
            .orElseThrow(() -> AppException.notFound("From Unit not found: " + fromUnitId));
        Unit toUnit = unitRepository.findById(toUnitId)
            .orElseThrow(() -> AppException.notFound("To Unit not found: " + toUnitId));

        if (!fromUnit.getType().equalsIgnoreCase(toUnit.getType())) {
            throw AppException.unprocessable("Cannot convert between incompatible unit types: " +
                fromUnit.getType() + " and " + toUnit.getType());
        }

        UnitConversion conversion = conversionRepository.findByFromUnitIdAndToUnitId(fromUnitId, toUnitId)
            .orElseThrow(() -> AppException.unprocessable("No conversion defined from " +
                fromUnit.getSymbol() + " to " + toUnit.getSymbol()));

        return qty.multiply(conversion.getFactor()).setScale(3, RoundingMode.HALF_UP);
    }
}
