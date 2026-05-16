package com.maintenance.controller;

import com.maintenance.dto.FailureRankDTO;
import com.maintenance.dto.FailureTrendDTO;
import com.maintenance.dto.MaintenancePredictionDTO;
import com.maintenance.service.AnalyticsService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('ADMIN')")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/failure-trends")
    public ResponseEntity<List<FailureTrendDTO>> getFailureTrends(
            @RequestParam(defaultValue = "WEEK") String period
    ) {
        return ResponseEntity.ok(analyticsService.getFailureTrends(period));
    }

    @GetMapping("/failure-rank")
    public ResponseEntity<List<FailureRankDTO>> getFailureRank() {
        return ResponseEntity.ok(analyticsService.getFailureRank());
    }

    @GetMapping("/maintenance-predictions")
    public ResponseEntity<List<MaintenancePredictionDTO>> getMaintenancePredictions() {
        return ResponseEntity.ok(analyticsService.getMaintenancePredictions());
    }
}
