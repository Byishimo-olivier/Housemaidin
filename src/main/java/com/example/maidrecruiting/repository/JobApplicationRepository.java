package com.example.maidrecruiting.repository;

import com.example.maidrecruiting.domain.JobApplication;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Integer> {
}
