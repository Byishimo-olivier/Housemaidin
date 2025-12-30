package com.example.maidrecruiting.repository;

import com.example.maidrecruiting.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Integer> {
    Optional<User> findByEmail(String email);

    // find users whose full name contains the query term (case-insensitive)
    java.util.List<User> findByFullNameContainingIgnoreCase(String fullName);
}
