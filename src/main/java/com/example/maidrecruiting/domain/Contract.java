package com.example.maidrecruiting.domain;

import com.example.maidrecruiting.domain.enums.ContractStatus;
import com.example.maidrecruiting.domain.enums.SalaryType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "contracts")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Contract {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employer_id", nullable = false)
    private User employer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maid_id", nullable = false)
    private User maid;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_id")
    private Job job;

    private String title;

    @Column(columnDefinition = "text")
    private String description;

    private LocalDateTime startDate;
    private LocalDateTime endDate;

    private BigDecimal salary;
    @Column(name = "salary_type", columnDefinition = "salary_type")
    @JdbcTypeCode(SqlTypes.OTHER)
    private SalaryType salaryType;

    @Column(columnDefinition = "text")
    private String terms;

    @Column(name = "status", columnDefinition = "contract_status")
    @JdbcTypeCode(SqlTypes.OTHER)
    private ContractStatus status;

    private LocalDateTime employerSignedAt;
    private LocalDateTime maidSignedAt;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false, insertable = false)
    private LocalDateTime updatedAt;
}
