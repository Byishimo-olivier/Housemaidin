package com.example.maidrecruiting.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class UpdateMaidProfileRequest {
    private String dateOfBirth; // ISO string
    private Integer experience;
    private List<String> specializations;
    private List<String> languages;
    private List<String> certifications;
    private String profileImage;
    private String bio;
    private BigDecimal hourlyRate;
    private com.example.maidrecruiting.domain.enums.Availability availability;
}
