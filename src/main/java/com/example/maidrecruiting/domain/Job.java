package com.example.maidrecruiting.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDateTime;

import com.example.maidrecruiting.domain.enums.JobType;
import com.example.maidrecruiting.domain.enums.SalaryType;
import com.example.maidrecruiting.domain.enums.JobStatus;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Entity
@Table(name = "jobs")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Job {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employer_id", nullable = false)
    private User employer;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "text", nullable = false)
    private String description;

    // JSONB for requirements
    @Column(columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    private String requirements;

    private BigDecimal salaryMin;
    private BigDecimal salaryMax;

    // use the converter to write a PG enum object
    @Column(name = "salary_type", columnDefinition = "salary_type")
    @JdbcTypeCode(SqlTypes.OTHER)
    private SalaryType salaryType;



    @Column(nullable = false)
    private String location;

    private String city;
    private String country;

    // PostgreSQL enum type for job_type — the converter will provide PG enum objects
    @Column(name = "job_type", columnDefinition = "job_type")
    @JdbcTypeCode(SqlTypes.OTHER)
    private JobType jobType;

    // replace existing status field (String) with enum-backed field
    @Column(name = "status", columnDefinition = "job_status")
    @JdbcTypeCode(SqlTypes.OTHER)
    private JobStatus status;

    private Integer experienceRequired = 0;

    private LocalDateTime startDate;
    private LocalDateTime endDate;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public JobStatus getStatus() { return status; }
    public void setStatus(JobStatus status) { this.status = status; }
}
