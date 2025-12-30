package com.example.maidrecruiting.controller;

import com.example.maidrecruiting.domain.JobApplication;
import com.example.maidrecruiting.dto.CreateApplicationRequest;
import com.example.maidrecruiting.security.SecurityUtils;
import com.example.maidrecruiting.service.JobApplicationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/applications")
public class JobApplicationController {

    private final JobApplicationService applicationService;

    public JobApplicationController(JobApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @PostMapping
    @PreAuthorize("hasRole('MAID')")
    public ResponseEntity<JobApplication> apply(@Valid @RequestBody CreateApplicationRequest req) {
        String email = SecurityUtils.getCurrentUserEmail();
        JobApplication app = applicationService.apply(req, email);
        return ResponseEntity.ok(app);
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('MAID')")
    public ResponseEntity<List<JobApplication>> myApplications() {
        String email = SecurityUtils.getCurrentUserEmail();
        return ResponseEntity.ok(applicationService.listByMaid(email));
    }
}
