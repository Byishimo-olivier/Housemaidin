package com.example.maidrecruiting.dto;

import com.example.maidrecruiting.domain.enums.UserType;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class UserProfileResponse {
    private Integer id;
    private String email;
    private String phone;
    private UserType userType;
    private Boolean profileCompleted;
    private Boolean verified;
    private LocalDateTime createdAt;

    // extra profile fields for frontend convenience
    private String name;
    private String avatar;
    private String location;
    private String resume;
    private List<String> skills;

    // UI convenience fields used by frontend
    private java.math.BigDecimal rating;
    private Integer reviewsCount;
    private Integer profileViews;
    private String salaryRange;
    private Integer experienceYears;

    private Integer unreadMessages;
    private Integer notificationsCount;

    // public key for E2EE (base64)
    private String publicKey;
}
