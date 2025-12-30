package com.example.maidrecruiting.repository;

import com.example.maidrecruiting.domain.NotificationPreference;
import com.example.maidrecruiting.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface NotificationPreferenceRepository extends JpaRepository<NotificationPreference, Integer> {
    Optional<NotificationPreference> findByUser(User user);
}
