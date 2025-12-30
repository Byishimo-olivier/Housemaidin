package com.example.maidrecruiting.controller;

import com.example.maidrecruiting.domain.Analytics;
import com.example.maidrecruiting.repository.AnalyticsRepository;
import com.example.maidrecruiting.service.AnalyticsService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/analytics")
public class AdminAnalyticsController {

    private final AnalyticsService analyticsService;
    private final AnalyticsRepository analyticsRepository;

    public AdminAnalyticsController(AnalyticsService analyticsService, AnalyticsRepository analyticsRepository) {
        this.analyticsService = analyticsService;
        this.analyticsRepository = analyticsRepository;
    }

    @PostMapping("/generate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Analytics> generate() {
        return ResponseEntity.ok(analyticsService.generateSnapshot());
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Analytics>> list() {
        return ResponseEntity.ok(analyticsRepository.findAll());
    }
}
