package com.nitc.murukku.master.controller;

import com.nitc.murukku.master.dto.UnitResponse;
import com.nitc.murukku.master.repository.UnitRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/units")
@RequiredArgsConstructor
@Tag(name = "Units", description = "Unit of measures")
public class UnitController {
    private final UnitRepository unitRepository;

    @GetMapping
    @Operation(summary = "List all units of measure")
    public ResponseEntity<List<UnitResponse>> listUnits() {
        var list = unitRepository.findAll().stream()
            .map(u -> new UnitResponse(u.getId(), u.getName(), u.getSymbol(), u.getType()))
            .toList();
        return ResponseEntity.ok(list);
    }
}
