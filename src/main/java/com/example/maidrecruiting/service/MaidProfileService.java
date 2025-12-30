package com.example.maidrecruiting.service;

import com.example.maidrecruiting.domain.MaidProfile;
import com.example.maidrecruiting.domain.User;
import com.example.maidrecruiting.dto.MaidProfileResponse;
import com.example.maidrecruiting.dto.UpdateMaidProfileRequest;
import com.example.maidrecruiting.repository.MaidProfileRepository;
import com.example.maidrecruiting.repository.UserRepository;
import com.example.maidrecruiting.security.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

@Service
public class MaidProfileService {

    private final MaidProfileRepository maidProfileRepository;
    private final UserRepository userRepository;

    public MaidProfileService(MaidProfileRepository maidProfileRepository, UserRepository userRepository) {
        this.maidProfileRepository = maidProfileRepository;
        this.userRepository = userRepository;
    }

    private User getCurrentUser() {
        String email = SecurityUtils.getCurrentUserEmail();
        return userRepository.findByEmail(email).orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    @Transactional
    public MaidProfileResponse updateProfile(UpdateMaidProfileRequest req) {
        org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(MaidProfileService.class);
        User user = getCurrentUser();
        log.debug("MaidProfileService.updateProfile called for user {} with {}", user.getEmail(), req);
        MaidProfile profile = maidProfileRepository.findByUser(user).orElseGet(() -> {
            MaidProfile p = new MaidProfile();
            p.setUser(user);
            return p;
        });

        if (req.getDateOfBirth() != null) {
            try {
                profile.setDateOfBirth(LocalDateTime.parse(req.getDateOfBirth()));
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException("Invalid dateOfBirth format, expected ISO local date-time");
            }
        }
        if (req.getExperience() != null) profile.setExperience(req.getExperience());
        if (req.getSpecializations() != null) profile.setSpecializations(req.getSpecializations());
        if (req.getLanguages() != null) profile.setLanguages(req.getLanguages());
        if (req.getCertifications() != null) profile.setCertifications(req.getCertifications());
        if (req.getProfileImage() != null) profile.setProfileImage(req.getProfileImage());
        if (req.getBio() != null) profile.setBio(req.getBio());
        if (req.getHourlyRate() != null) profile.setHourlyRate(req.getHourlyRate());
        if (req.getAvailability() != null) profile.setAvailability(req.getAvailability());

        MaidProfile saved = maidProfileRepository.save(profile);
        log.debug("Saved maid profile id={} for user {}", saved.getId(), user.getEmail());
        return toDto(saved);
    }

    public MaidProfileResponse getMyProfile() {
        User user = getCurrentUser();
        MaidProfile profile = maidProfileRepository.findByUser(user).orElse(null);
        if (profile == null) return null;
        return toDto(profile);
    }

    // get profile for an arbitrary user (used by UserService when looking up other users)
    public MaidProfileResponse getProfileForUser(String email) {
        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null) return null;
        MaidProfile profile = maidProfileRepository.findByUser(user).orElse(null);
        if (profile == null) return null;
        return toDto(profile);
    }

    private MaidProfileResponse toDto(MaidProfile p) {
        return MaidProfileResponse.builder()
                .id(p.getId())
                .userId(p.getUser() != null ? p.getUser().getId() : null)
                .dateOfBirth(p.getDateOfBirth() != null ? p.getDateOfBirth().toString() : null)
                .experience(p.getExperience())
                .specializations(p.getSpecializations())
                .languages(p.getLanguages())
                .certifications(p.getCertifications())
                .profileImage(p.getProfileImage())
                .bio(p.getBio())
                .hourlyRate(p.getHourlyRate())
                .availability(p.getAvailability() != null ? p.getAvailability().getValue() : null)
                .verificationStatus(p.getVerificationStatus() != null ? p.getVerificationStatus().toString() : null)
                .backgroundCheckStatus(p.getBackgroundCheckStatus())
                .rating(p.getRating() != null ? p.getRating() : BigDecimal.ZERO)
                .totalReviews(p.getTotalReviews())
                .createdAt(p.getCreatedAt())
                .build();
    }
}
