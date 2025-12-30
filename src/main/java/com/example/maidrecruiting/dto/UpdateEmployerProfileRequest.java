package com.example.maidrecruiting.dto;

import lombok.Data;

@Data
public class UpdateEmployerProfileRequest {
    private String companyName;
    private String businessType;
    private String address;
    private String city;
    private String country;
    private String profileImage;
    private String description;
}
