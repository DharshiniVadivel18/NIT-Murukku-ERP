package com.nitc.murukku.master;

import com.nitc.murukku.common.exception.AppException;
import com.nitc.murukku.master.entity.Unit;
import com.nitc.murukku.master.entity.UnitConversion;
import com.nitc.murukku.master.repository.UnitConversionRepository;
import com.nitc.murukku.master.repository.UnitRepository;
import com.nitc.murukku.master.service.UnitConversionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UnitConversionServiceTest {

    @Mock
    private UnitRepository unitRepository;

    @Mock
    private UnitConversionRepository conversionRepository;

    @InjectMocks
    private UnitConversionService conversionService;

    private Unit kg;
    private Unit g;
    private Unit packet;

    @BeforeEach
    void setUp() {
        kg = Unit.builder().id(1L).name("Kilogram").symbol("kg").type("WEIGHT").build();
        g = Unit.builder().id(2L).name("Gram").symbol("g").type("WEIGHT").build();
        packet = Unit.builder().id(6L).name("Packet").symbol("pkt").type("COUNT").build();
    }

    @Test
    @DisplayName("Convert 2.5 kg to grams = 2500.000 g")
    void testKgToGrams() {
        when(unitRepository.findById(1L)).thenReturn(Optional.of(kg));
        when(unitRepository.findById(2L)).thenReturn(Optional.of(g));
        when(conversionRepository.findByFromUnitIdAndToUnitId(1L, 2L)).thenReturn(Optional.of(
            UnitConversion.builder().fromUnit(kg).toUnit(g).factor(new BigDecimal("1000")).build()
        ));

        BigDecimal result = conversionService.convert(new BigDecimal("2.5"), 1L, 2L);
        assertEquals(new BigDecimal("2500.000"), result);
    }

    @Test
    @DisplayName("Reject conversion between incompatible types (WEIGHT vs COUNT)")
    void testIncompatibleTypes() {
        when(unitRepository.findById(1L)).thenReturn(Optional.of(kg));
        when(unitRepository.findById(6L)).thenReturn(Optional.of(packet));

        assertThrows(AppException.class, () -> conversionService.convert(new BigDecimal("1"), 1L, 6L));
    }
}
