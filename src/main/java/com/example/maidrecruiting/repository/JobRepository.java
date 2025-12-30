package com.example.maidrecruiting.repository;

import com.example.maidrecruiting.domain.Job;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JobRepository extends JpaRepository<Job, Integer> {
}
