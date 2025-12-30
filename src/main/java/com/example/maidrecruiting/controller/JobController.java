package com.example.maidrecruiting.controller;

import com.example.maidrecruiting.dto.CreateJobRequest;
import com.example.maidrecruiting.dto.JobResponse;
import com.example.maidrecruiting.security.SecurityUtils;
import com.example.maidrecruiting.service.JobService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/jobs")
public class JobController {

    private final JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    @GetMapping
    public ResponseEntity<List<JobResponse>> listJobs() {
        return ResponseEntity.ok(jobService.listAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<JobResponse> getJob(@PathVariable Integer id) {
        return ResponseEntity.ok(jobService.getById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('EMPLOYER')")
    public ResponseEntity<JobResponse> createJob(@Valid @RequestBody CreateJobRequest req) {
        String email = SecurityUtils.getCurrentUserEmail();
        return ResponseEntity.ok(jobService.createJob(req, email));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('EMPLOYER')")
    public ResponseEntity<JobResponse> updateJob(@PathVariable Integer id, @Valid @RequestBody CreateJobRequest req) {
        String email = SecurityUtils.getCurrentUserEmail();
        return ResponseEntity.ok(jobService.updateJob(id, req, email));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('EMPLOYER') or hasRole('ADMIN')")
    public ResponseEntity<?> deleteJob(@PathVariable Integer id) {
        String email = SecurityUtils.getCurrentUserEmail();
        jobService.deleteJob(id, email);
        return ResponseEntity.noContent().build();
    }
}
