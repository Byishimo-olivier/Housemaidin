package com.example.maidrecruiting.controller;

import com.example.maidrecruiting.dto.MaidProfileResponse;
import com.example.maidrecruiting.dto.UpdateMaidProfileRequest;
import com.example.maidrecruiting.service.MaidProfileService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/maids")
public class MaidProfileController {

    private final MaidProfileService maidProfileService;

    public MaidProfileController(MaidProfileService maidProfileService) {
        this.maidProfileService = maidProfileService;
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('MAID')")
    public ResponseEntity<MaidProfileResponse> me() {
        return ResponseEntity.ok(maidProfileService.getMyProfile());
    }

    @PutMapping("/me")
    @PreAuthorize("hasRole('MAID')")
    public ResponseEntity<MaidProfileResponse> update(@Valid @RequestBody UpdateMaidProfileRequest req) {
        return ResponseEntity.ok(maidProfileService.updateProfile(req));
    }
}
