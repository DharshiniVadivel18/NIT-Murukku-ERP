package com.nitc.murukku.dashboard.controller;

import com.nitc.murukku.dashboard.dto.DashboardKpiResponse;
import com.nitc.murukku.dashboard.dto.RevenueTrendPoint;
import com.nitc.murukku.dashboard.dto.SalesmanLeaderboardEntry;
import com.nitc.murukku.dashboard.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboard", description = "Owner & Admin business health KPIs, revenue trends and sales analytics")
public class DashboardController {
    private final DashboardService dashboardService;

    @GetMapping("/kpis")
    @Operation(summary = "Get top-level KPI metrics summary")
    public ResponseEntity<DashboardKpiResponse> getKpis() {
        return ResponseEntity.ok(dashboardService.getKpiSummary());
    }

    @GetMapping("/revenue-trend")
    @Operation(summary = "Get 6-month monthly revenue chart data")
    public ResponseEntity<List<RevenueTrendPoint>> getRevenueTrend() {
        return ResponseEntity.ok(dashboardService.getRevenueTrend());
    }

    @GetMapping("/leaderboard")
    @Operation(summary = "Get Salesman performance ranking")
    public ResponseEntity<List<SalesmanLeaderboardEntry>> getLeaderboard() {
        return ResponseEntity.ok(dashboardService.getLeaderboard());
    }
}
