package com.example.maidrecruiting.repository;

import com.example.maidrecruiting.domain.MaidProfile;
import com.example.maidrecruiting.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MaidProfileRepository extends JpaRepository<MaidProfile, Integer> {
    Optional<MaidProfile> findByUser(User user);
}
