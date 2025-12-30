package com.example.maidrecruiting.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class MaidProfileResponse {
    private Integer id;
    private Integer userId;
    private String dateOfBirth;
    private Integer experience;
    private List<String> specializations;
    private List<String> languages;
    private List<String> certifications;
    private String profileImage;
    private String bio;
    private BigDecimal hourlyRate;
    private String availability;
    private String verificationStatus;
    private String backgroundCheckStatus;
    private BigDecimal rating;
    private Integer totalReviews;
    private LocalDateTime createdAt;
}
