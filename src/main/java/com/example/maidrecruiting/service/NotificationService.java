package com.example.maidrecruiting.service;

import com.example.maidrecruiting.domain.Notification;
import com.example.maidrecruiting.domain.NotificationPreference;
import com.example.maidrecruiting.domain.User;
import com.example.maidrecruiting.repository.NotificationRepository;
import com.example.maidrecruiting.repository.NotificationPreferenceRepository;
import com.example.maidrecruiting.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final NotificationPreferenceRepository preferenceRepository;
    private final EmailService emailService;

    public NotificationService(NotificationRepository notificationRepository, UserRepository userRepository, NotificationPreferenceRepository preferenceRepository, EmailService emailService) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
        this.preferenceRepository = preferenceRepository;
        this.emailService = emailService;
    }

    @Transactional
    public Notification createNotification(Integer userId, com.example.maidrecruiting.domain.enums.NotificationType type, String title, String content, Integer relatedId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        Notification n = Notification.builder()
                .user(user)
                .type(type)
                .title(title)
                .content(content)
                .relatedId(relatedId)
                .isRead(false)
                .build();
        Notification saved = notificationRepository.save(n);

        // Decide whether to send an email based on user preferences
        Optional<NotificationPreference> prefOpt = preferenceRepository.findByUser(user);
        boolean sendEmail = true; // defaults in DB are true if preference missing
        if (prefOpt.isPresent()) {
            NotificationPreference pref = prefOpt.get();
            switch (type) {
                case MESSAGE:
                    sendEmail = Boolean.TRUE.equals(pref.getMessageNotifications()) && Boolean.TRUE.equals(pref.getEmailNotifications());
                    break;
                case CONTRACT:
                    sendEmail = Boolean.TRUE.equals(pref.getContractNotifications()) && Boolean.TRUE.equals(pref.getEmailNotifications());
                    break;
                case RATING:
                    sendEmail = Boolean.TRUE.equals(pref.getRatingNotifications()) && Boolean.TRUE.equals(pref.getEmailNotifications());
                    break;
                case JOB_MATCH:
                    sendEmail = Boolean.TRUE.equals(pref.getJobMatchNotifications()) && Boolean.TRUE.equals(pref.getEmailNotifications());
                    break;
                default:
                    sendEmail = Boolean.TRUE.equals(pref.getEmailNotifications());
            }
        }

        if (sendEmail) {
            emailService.sendEmail(user.getEmail(), title, content);
        }

        return saved;
    }

    public List<Notification> forCurrentUser(String email) {
        User user = userRepository.findByEmail(email).orElseThrow(() -> new IllegalArgumentException("User not found"));
        return notificationRepository.findByUserOrderByCreatedAtDesc(user);
    }

    @Transactional
    public Notification markRead(Integer id, String email) {
        Notification n = notificationRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Notification not found"));
        if (!n.getUser().getEmail().equals(email)) throw new SecurityException("Not allowed");
        n.setIsRead(true);
        return notificationRepository.save(n);
    }
}
