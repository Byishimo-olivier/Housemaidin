package com.example.maidrecruiting.service;

import com.example.maidrecruiting.domain.Analytics;
import com.example.maidrecruiting.repository.AnalyticsRepository;
import com.example.maidrecruiting.repository.ContractRepository;
import com.example.maidrecruiting.repository.JobApplicationRepository;
import com.example.maidrecruiting.repository.JobRepository;
import com.example.maidrecruiting.repository.RatingRepository;
import com.example.maidrecruiting.repository.TransactionRepository;
import com.example.maidrecruiting.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class AnalyticsService {

    private final AnalyticsRepository analyticsRepository;
    private final UserRepository userRepository;
    private final JobRepository jobRepository;
    private final JobApplicationRepository jobApplicationRepository;
    private final ContractRepository contractRepository;
    private final TransactionRepository transactionRepository;
    private final RatingRepository ratingRepository;

    public AnalyticsService(AnalyticsRepository analyticsRepository, UserRepository userRepository, JobRepository jobRepository, JobApplicationRepository jobApplicationRepository, ContractRepository contractRepository, TransactionRepository transactionRepository, RatingRepository ratingRepository) {
        this.analyticsRepository = analyticsRepository;
        this.userRepository = userRepository;
        this.jobRepository = jobRepository;
        this.jobApplicationRepository = jobApplicationRepository;
        this.contractRepository = contractRepository;
        this.transactionRepository = transactionRepository;
        this.ratingRepository = ratingRepository;
    }

    @Transactional
    public Analytics generateSnapshot() {
        long totalUsers = userRepository.count();
        long totalEmployers = userRepository.findAll().stream().filter(u -> u.getRole() != null && u.getRole().name().equals("EMPLOYER")).count();
        long totalMaids = userRepository.findAll().stream().filter(u -> u.getRole() != null && u.getRole().name().equals("MAID")).count();
        long totalJobs = jobRepository.count();
        long totalApplications = jobApplicationRepository.count();
        long totalContracts = contractRepository.count();
        BigDecimal totalRevenue = transactionRepository.sumCompletedAmounts();
        double averageRating = ratingRepository.findAll().stream().mapToInt(r -> r.getRating() == null ? 0 : r.getRating()).average().orElse(0.0);

        Analytics a = Analytics.builder()
                .date(LocalDateTime.now())
                .totalUsers((int) totalUsers)
                .totalEmployers((int) totalEmployers)
                .totalMaids((int) totalMaids)
                .totalJobs((int) totalJobs)
                .totalApplications((int) totalApplications)
                .totalContracts((int) totalContracts)
                .totalRevenue(totalRevenue)
                .averageRating(BigDecimal.valueOf(averageRating))
                .build();
        return analyticsRepository.save(a);
    }
}
