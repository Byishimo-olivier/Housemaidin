package com.example.maidrecruiting.controller;

import com.example.maidrecruiting.domain.Notification;
import com.example.maidrecruiting.security.SecurityUtils;
import com.example.maidrecruiting.service.NotificationService;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<Notification>> myNotifications() {
        String email = SecurityUtils.getCurrentUserEmail();
        return ResponseEntity.ok(notificationService.forCurrentUser(email));
    }

    @PutMapping("/{id}/read")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Notification> markRead(@PathVariable Integer id) {
        String email = SecurityUtils.getCurrentUserEmail();
        return ResponseEntity.ok(notificationService.markRead(id, email));
    }

    // Admin/system endpoint to create a notification for a user
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Notification> create(@RequestBody CreateNotificationRequest req) {
        com.example.maidrecruiting.domain.enums.NotificationType t = com.example.maidrecruiting.domain.enums.NotificationType.fromValue(req.getType());
        Notification n = notificationService.createNotification(req.getUserId(), t, req.getTitle(), req.getContent(), req.getRelatedId());
        return ResponseEntity.ok(n);
    }

    public static class CreateNotificationRequest {
        @NotNull
        public Integer userId;
        @NotNull
        public String type;
        @NotNull
        public String title;
        public String content;
        public Integer relatedId;

        public Integer getUserId() { return userId; }
        public String getType() { return type; }
        public String getTitle() { return title; }
        public String getContent() { return content; }
        public Integer getRelatedId() { return relatedId; }
    }
}
