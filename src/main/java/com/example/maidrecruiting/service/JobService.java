package com.example.maidrecruiting.service;

import com.example.maidrecruiting.domain.Job;
import com.example.maidrecruiting.domain.User;
import com.example.maidrecruiting.domain.enums.JobStatus;
import com.example.maidrecruiting.domain.enums.JobType;
import com.example.maidrecruiting.domain.enums.SalaryType;
import com.example.maidrecruiting.dto.CreateJobRequest;
import com.example.maidrecruiting.dto.JobResponse;
import com.example.maidrecruiting.repository.JobRepository;
import com.example.maidrecruiting.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class JobService {

    private final JobRepository jobRepository;
    private final UserRepository userRepository;

    public JobService(JobRepository jobRepository, UserRepository userRepository) {
        this.jobRepository = jobRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public JobResponse createJob(CreateJobRequest req, String employerEmail) {
        User employer = userRepository.findByEmail(employerEmail).orElseThrow(() -> new IllegalArgumentException("Employer not found"));
        Job job = Job.builder()
                .employer(employer)
                .title(req.getTitle())
                .description(req.getDescription())
                .requirements(req.getRequirements())
                .salaryMin(req.getSalaryMin())
                .salaryMax(req.getSalaryMax())
                .salaryType(req.getSalaryType() != null ? SalaryType.fromString(req.getSalaryType()) : null)
                .location(req.getLocation())
                .city(req.getCity())
                .country(req.getCountry())
                .jobType(req.getJobType() != null ? JobType.fromString(req.getJobType()) : null)
                .status(req.getStatus() != null ? JobStatus.fromString(req.getStatus()) : JobStatus.OPEN)
                .experienceRequired(req.getExperienceRequired())
                .startDate(req.getStartDate())
                .endDate(req.getEndDate())
                .build();
        Job saved = jobRepository.save(job);
        return toDto(saved);
    }

    public List<JobResponse> listAll() {
        return jobRepository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    public JobResponse getById(Integer id) {
        return jobRepository.findById(id).map(this::toDto).orElseThrow(() -> new IllegalArgumentException("Job not found"));
    }

    @Transactional
    public JobResponse updateJob(Integer id, CreateJobRequest req, String employerEmail) {
        Job job = jobRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Job not found"));
        if (!job.getEmployer().getEmail().equals(employerEmail)) throw new SecurityException("Not allowed");
        job.setTitle(req.getTitle());
        job.setDescription(req.getDescription());
        job.setRequirements(req.getRequirements());
        job.setSalaryMin(req.getSalaryMin());
        job.setSalaryMax(req.getSalaryMax());
        if (req.getSalaryType() != null) job.setSalaryType(SalaryType.fromString(req.getSalaryType()));
        job.setLocation(req.getLocation());
        job.setCity(req.getCity());
        job.setCountry(req.getCountry());
        if (req.getJobType() != null) job.setJobType(JobType.fromString(req.getJobType()));
        job.setExperienceRequired(req.getExperienceRequired());
        job.setStartDate(req.getStartDate());
        job.setEndDate(req.getEndDate());
        Job saved = jobRepository.save(job);
        return toDto(saved);
    }

    public void deleteJob(Integer id, String employerEmail) {
        Job job = jobRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Job not found"));
        if (!job.getEmployer().getEmail().equals(employerEmail)) throw new SecurityException("Not allowed");
        jobRepository.delete(job);
    }

    private JobResponse toDto(Job job) {
        return JobResponse.builder()
                .id(job.getId())
                .employerId(job.getEmployer() != null ? job.getEmployer().getId() : null)
                .title(job.getTitle())
                .description(job.getDescription())
                .requirements(job.getRequirements())
                .salaryMin(job.getSalaryMin())
                .salaryMax(job.getSalaryMax())
                .salaryType(job.getSalaryType() != null ? job.getSalaryType().name() : null)
                .location(job.getLocation())
                .city(job.getCity())
                .country(job.getCountry())
                .jobType(job.getJobType() != null ? job.getJobType().name() : null)
                .status(job.getStatus() != null ? job.getStatus().name() : null)
                .experienceRequired(job.getExperienceRequired())
                .startDate(job.getStartDate())
                .endDate(job.getEndDate())
                .createdAt(job.getCreatedAt())
                .build();
    }
}
