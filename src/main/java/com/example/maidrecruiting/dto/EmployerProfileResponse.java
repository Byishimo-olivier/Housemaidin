package com.example.maidrecruiting.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class EmployerProfileResponse {
    private Integer id;
    private Integer userId;
    private String companyName;
    private String businessType;
    private String address;
    private String city;
    private String country;
    private String profileImage;
    private String description;
    private String verificationStatus;
    private BigDecimal rating;
    private Integer totalReviews;
    private LocalDateTime createdAt;
}
