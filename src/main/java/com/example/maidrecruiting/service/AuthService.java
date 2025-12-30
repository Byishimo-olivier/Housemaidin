package com.example.maidrecruiting.service;

import com.example.maidrecruiting.domain.User;
import com.example.maidrecruiting.domain.enums.UserRole;
import com.example.maidrecruiting.domain.enums.UserType;
import com.example.maidrecruiting.dto.AuthResponse;
import com.example.maidrecruiting.dto.RegisterRequest;
import com.example.maidrecruiting.repository.UserRepository;
import com.example.maidrecruiting.security.JwtTokenProvider;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager, JwtTokenProvider jwtTokenProvider) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email already registered");
        }

        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .userType(request.getUserType())
                .profileCompleted(false)
                .verified(false)
                .build();

        // Simple role mapping: if userType is employer -> EMPLOYER else MAID
        if (request.getUserType() == UserType.EMPLOYER) {
            user.setRole(UserRole.EMPLOYER);
        } else if (request.getUserType() == UserType.MAID) {
            user.setRole(UserRole.MAID);
        } else {
            user.setRole(UserRole.USER);
        }

        userRepository.save(user);
        String token = jwtTokenProvider.generateToken(user.getEmail());
        return new AuthResponse(token);
    }

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AuthService.class);

    public AuthResponse login(String email, String password) {
        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, password));
        } catch (org.springframework.security.core.AuthenticationException ex) {
            log.info("Authentication failed for email {}: {}", email, ex.getMessage());
            throw ex;
        }
        String token = jwtTokenProvider.generateToken(email);
        return new AuthResponse(token);
    }
}
