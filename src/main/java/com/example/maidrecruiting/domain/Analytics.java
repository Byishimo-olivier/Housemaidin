package com.example.maidrecruiting.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "analytics")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Analytics {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private LocalDateTime date;
    private Integer totalUsers;
    private Integer totalEmployers;
    private Integer totalMaids;
    private Integer totalJobs;
    private Integer totalApplications;
    private Integer totalContracts;
    private BigDecimal totalRevenue;
    private BigDecimal averageRating;

    @CreationTimestamp
    private LocalDateTime createdAt;
}
