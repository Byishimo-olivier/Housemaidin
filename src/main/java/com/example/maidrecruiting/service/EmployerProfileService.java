package com.example.maidrecruiting.service;

import com.example.maidrecruiting.domain.EmployerProfile;
import com.example.maidrecruiting.domain.User;
import com.example.maidrecruiting.dto.EmployerProfileResponse;
import com.example.maidrecruiting.dto.UpdateEmployerProfileRequest;
import com.example.maidrecruiting.repository.EmployerProfileRepository;
import com.example.maidrecruiting.repository.UserRepository;
import com.example.maidrecruiting.security.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class EmployerProfileService {

    private final EmployerProfileRepository employerProfileRepository;
    private final UserRepository userRepository;

    public EmployerProfileService(EmployerProfileRepository employerProfileRepository, UserRepository userRepository) {
        this.employerProfileRepository = employerProfileRepository;
        this.userRepository = userRepository;
    }

    private User getCurrentUser() {
        String email = SecurityUtils.getCurrentUserEmail();
        return userRepository.findByEmail(email).orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    @Transactional
    public EmployerProfileResponse updateProfile(UpdateEmployerProfileRequest req) {
        org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(EmployerProfileService.class);
        User user = getCurrentUser();
        log.debug("EmployerProfileService.updateProfile called for user {} with {}", user.getEmail(), req);
        EmployerProfile profile = employerProfileRepository.findByUser(user).orElseGet(() -> {
            EmployerProfile p = new EmployerProfile();
            p.setUser(user);
            return p;
        });

        if (req.getCompanyName() != null) profile.setCompanyName(req.getCompanyName());
        if (req.getBusinessType() != null) profile.setBusinessType(req.getBusinessType());
        if (req.getAddress() != null) profile.setAddress(req.getAddress());
        if (req.getCity() != null) profile.setCity(req.getCity());
        if (req.getCountry() != null) profile.setCountry(req.getCountry());
        if (req.getProfileImage() != null) profile.setProfileImage(req.getProfileImage());
        if (req.getDescription() != null) profile.setDescription(req.getDescription());

        EmployerProfile saved = employerProfileRepository.save(profile);
        log.debug("Saved employer profile id={} for user {}", saved.getId(), user.getEmail());
        return toDto(saved);
    }

    public EmployerProfileResponse getMyProfile() {
        User user = getCurrentUser();
        EmployerProfile profile = employerProfileRepository.findByUser(user).orElse(null);
        if (profile == null) return null;
        return toDto(profile);
    }

    public EmployerProfileResponse getProfileForUser(String email) {
        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null) return null;
        EmployerProfile profile = employerProfileRepository.findByUser(user).orElse(null);
        if (profile == null) return null;
        return toDto(profile);
    }

    private EmployerProfileResponse toDto(EmployerProfile p) {
        return EmployerProfileResponse.builder()
                .id(p.getId())
                .userId(p.getUser() != null ? p.getUser().getId() : null)
                .companyName(p.getCompanyName())
                .businessType(p.getBusinessType())
                .address(p.getAddress())
                .city(p.getCity())
                .country(p.getCountry())
                .profileImage(p.getProfileImage())
                .description(p.getDescription())
                .verificationStatus(p.getVerificationStatus() != null ? p.getVerificationStatus().toString() : null)
                .rating(p.getRating() != null ? p.getRating() : BigDecimal.ZERO)
                .totalReviews(p.getTotalReviews())
                .createdAt(p.getCreatedAt())
                .build();
    }
}
