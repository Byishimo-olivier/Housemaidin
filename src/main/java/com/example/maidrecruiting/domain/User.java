package com.example.maidrecruiting.domain;

import com.example.maidrecruiting.domain.enums.UserRole;
import com.example.maidrecruiting.domain.enums.UserType;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(name = "role")
    private UserRole role;  

    private String phone;

    @Column(name = "full_name")
    private String fullName;

    private String avatar;

    private String location;

    // optional resume/CV URL
    @Column(columnDefinition = "text")
    private String resume;

    @Column(columnDefinition = "text")
    private String publicKey;

   @Column(name = "user_type", nullable = false)
    private UserType userType;


    private Boolean profileCompleted = false;

    private Boolean verified = false;

    @CreationTimestamp
    private LocalDateTime createdAt;
}
