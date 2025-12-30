package com.example.maidrecruiting.repository;

import com.example.maidrecruiting.domain.Notification;
import com.example.maidrecruiting.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Integer> {
    List<Notification> findByUserOrderByCreatedAtDesc(User user);
}
