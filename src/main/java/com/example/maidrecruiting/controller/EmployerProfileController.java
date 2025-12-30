package com.example.maidrecruiting.controller;

import com.example.maidrecruiting.dto.EmployerProfileResponse;
import com.example.maidrecruiting.dto.UpdateEmployerProfileRequest;
import com.example.maidrecruiting.service.EmployerProfileService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/employers")
public class EmployerProfileController {

    private final EmployerProfileService employerProfileService;

    public EmployerProfileController(EmployerProfileService employerProfileService) {
        this.employerProfileService = employerProfileService;
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('EMPLOYER')")
    public ResponseEntity<EmployerProfileResponse> me() {
        return ResponseEntity.ok(employerProfileService.getMyProfile());
    }

    @PutMapping("/me")
    @PreAuthorize("hasRole('EMPLOYER')")
    public ResponseEntity<EmployerProfileResponse> update(@Valid @RequestBody UpdateEmployerProfileRequest req) {
        return ResponseEntity.ok(employerProfileService.updateProfile(req));
    }
}
