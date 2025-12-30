package com.example.maidrecruiting.repository;

import com.example.maidrecruiting.domain.EmployerProfile;
import com.example.maidrecruiting.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EmployerProfileRepository extends JpaRepository<EmployerProfile, Integer> {
    Optional<EmployerProfile> findByUser(User user);
}
