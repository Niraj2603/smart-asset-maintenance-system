package com.maintenance.controller;

import com.maintenance.dto.SensorReadingDTO;
import com.maintenance.dto.SensorReadingRequest;
import com.maintenance.service.ReadingService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/readings")
@RequiredArgsConstructor
public class ReadingController {

    private final ReadingService readingService;

    @PostMapping
    @PreAuthorize("hasAuthority('OPERATOR')")
    public ResponseEntity<List<SensorReadingDTO>> submitReadings(@RequestBody SensorReadingRequest request) {
        return ResponseEntity.ok(readingService.submitReadings(request));
    }

    @GetMapping("/{machineId}")
    public ResponseEntity<List<SensorReadingDTO>> getRecentReadings(
            @PathVariable String machineId,
            @RequestParam(defaultValue = "1") int hours
    ) {
        return ResponseEntity.ok(readingService.getRecentReadings(machineId, hours));
    }
}
