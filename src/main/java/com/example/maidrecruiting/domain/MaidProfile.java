package com.example.maidrecruiting.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;

@Entity
@Table(name = "maid_profiles")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MaidProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    private LocalDateTime dateOfBirth;
    private Integer experience = 0;

    @Column(columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    private List<String> specializations;

    @Column(columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    private List<String> languages;

    @Column(columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    private List<String> certifications;

    private String profileImage;

    @Column(columnDefinition = "text")
    private String bio;

    private BigDecimal hourlyRate;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private com.example.maidrecruiting.domain.enums.Availability availability;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private com.example.maidrecruiting.domain.enums.VerificationStatus verificationStatus;

    @Column(length = 20)
    private String backgroundCheckStatus;

    private BigDecimal rating = BigDecimal.ZERO;
    private Integer totalReviews = 0;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @org.hibernate.annotations.UpdateTimestamp
    private LocalDateTime updatedAt;
}
