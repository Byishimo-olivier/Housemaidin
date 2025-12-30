package com.example.maidrecruiting.service;

import com.example.maidrecruiting.domain.Job;
import com.example.maidrecruiting.domain.JobApplication;
import com.example.maidrecruiting.domain.User;
import com.example.maidrecruiting.domain.enums.ApplicationStatus;
import com.example.maidrecruiting.dto.CreateApplicationRequest;
import com.example.maidrecruiting.repository.JobApplicationRepository;
import com.example.maidrecruiting.repository.JobRepository;
import com.example.maidrecruiting.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class JobApplicationService {

    private final JobApplicationRepository applicationRepository;
    private final JobRepository jobRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public JobApplicationService(JobApplicationRepository applicationRepository, JobRepository jobRepository, UserRepository userRepository, NotificationService notificationService) {
        this.applicationRepository = applicationRepository;
        this.jobRepository = jobRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public JobApplication apply(CreateApplicationRequest req, String maidEmail) {
        User maid = userRepository.findByEmail(maidEmail).orElseThrow(() -> new IllegalArgumentException("Maid not found"));
        Job job = jobRepository.findById(req.getJobId()).orElseThrow(() -> new IllegalArgumentException("Job not found"));
        JobApplication app = JobApplication.builder()
                .job(job)
                .maid(maid)
                .coverLetter(req.getCoverLetter())
                .status(ApplicationStatus.PENDING)
                .build();
        app.setAppliedAt(LocalDateTime.now());
        JobApplication saved = applicationRepository.save(app);
        // Notify the employer about new application
        notificationService.createNotification(job.getEmployer().getId(), com.example.maidrecruiting.domain.enums.NotificationType.APPLICATION, "New application for your job", "A maid has applied to your job: " + job.getTitle(), saved.getId());
        return saved;
    }

    public List<JobApplication> listByMaid(String maidEmail) {
        User maid = userRepository.findByEmail(maidEmail).orElseThrow(() -> new IllegalArgumentException("Maid not found"));
        return applicationRepository.findAll().stream().filter(a -> a.getMaid().getId().equals(maid.getId())).toList();
    }
}
