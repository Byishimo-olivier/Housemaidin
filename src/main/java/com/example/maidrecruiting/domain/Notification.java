package com.example.maidrecruiting.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "varchar(50)")
    private com.example.maidrecruiting.domain.enums.NotificationType type;

    private String title;

    @Column(columnDefinition = "text")
    private String content;

    private Integer relatedId;
    private Boolean isRead = false;

    @CreationTimestamp
    private LocalDateTime createdAt;
}
