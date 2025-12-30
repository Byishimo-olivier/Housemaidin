package com.example.maidrecruiting.service;

import com.example.maidrecruiting.domain.User;
import com.example.maidrecruiting.dto.UpdateUserRequest;
import com.example.maidrecruiting.dto.UserProfileResponse;
import com.example.maidrecruiting.repository.UserRepository;
import com.example.maidrecruiting.security.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final MaidProfileService maidProfileService;
    private final EmployerProfileService employerProfileService;
    private final com.fasterxml.jackson.databind.ObjectMapper objectMapper;

    public UserService(UserRepository userRepository, MaidProfileService maidProfileService, EmployerProfileService employerProfileService, com.fasterxml.jackson.databind.ObjectMapper objectMapper) {
        this.userRepository = userRepository;
        this.maidProfileService = maidProfileService;
        this.employerProfileService = employerProfileService;
        this.objectMapper = objectMapper;
    }

    public User getCurrentUser() {
        String email = SecurityUtils.getCurrentUserEmail();
        return userRepository.findByEmail(email).orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    @Transactional
    public UserProfileResponse updateProfile(UpdateUserRequest req) {
        org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(UserService.class);
        User user = getCurrentUser();
        log.debug("Updating profile for user {} with payload {}", user.getEmail(), req);
        if (req.getPhone() != null) user.setPhone(req.getPhone());
        if (req.getProfileCompleted() != null) user.setProfileCompleted(req.getProfileCompleted());

        // new profile fields
        if (req.getName() != null) user.setFullName(req.getName());
        if (req.getAvatar() != null) user.setAvatar(req.getAvatar());
        if (req.getLocation() != null) user.setLocation(req.getLocation());

        userRepository.save(user);
        log.debug("Saved user {} (id={})", user.getEmail(), user.getId());

        // propagate to maid/employer profiles if applicable
        if (user.getUserType() != null) {
            switch (user.getUserType()) {
                case MAID:
                    com.example.maidrecruiting.dto.UpdateMaidProfileRequest mreq = new com.example.maidrecruiting.dto.UpdateMaidProfileRequest();
                    if (req.getAvatar() != null) mreq.setProfileImage(req.getAvatar());
                    if (req.getSkills() != null) {
                        // pass through the list directly (MaidProfileRequest expects List<String>)
                        mreq.setSpecializations(req.getSkills());
                    }
                    if (req.getLocation() != null) mreq.setBio(req.getLocation()); // store simple location in bio for now
                    maidProfileService.updateProfile(mreq);
                    break;
                case EMPLOYER:
                    com.example.maidrecruiting.dto.UpdateEmployerProfileRequest ereq = new com.example.maidrecruiting.dto.UpdateEmployerProfileRequest();
                    if (req.getName() != null) ereq.setCompanyName(req.getName());
                    if (req.getAvatar() != null) ereq.setProfileImage(req.getAvatar());
                    if (req.getLocation() != null) ereq.setAddress(req.getLocation());
                    employerProfileService.updateProfile(ereq);
                    break;
                default:
                    break;
            }
        }

        // build response, include some profile fields for frontend convenience
        java.util.List<String> skills = null;
        if (user.getUserType() == com.example.maidrecruiting.domain.enums.UserType.MAID) {
            com.example.maidrecruiting.dto.MaidProfileResponse mp = maidProfileService.getMyProfile();
            if (mp != null && mp.getSpecializations() != null) {
                // specializations already a List<String>
                skills = mp.getSpecializations();
            }
        }

        // populate rating/reviews/experience/salary from profile tables when available
        java.math.BigDecimal rating = null;
        Integer reviewsCount = null;
        Integer experience = null;
        String salaryRange = null;
        Integer profileViews = null;

        if (user.getUserType() == com.example.maidrecruiting.domain.enums.UserType.MAID) {
            com.example.maidrecruiting.dto.MaidProfileResponse mp = maidProfileService.getMyProfile();
            if (mp != null) {
                rating = mp.getRating();
                reviewsCount = mp.getTotalReviews();
                experience = mp.getExperience();
                if (mp.getHourlyRate() != null) {
                    salaryRange = String.format("RWF %s/hr", mp.getHourlyRate().toPlainString());
                }
            }
        } else if (user.getUserType() == com.example.maidrecruiting.domain.enums.UserType.EMPLOYER) {
            com.example.maidrecruiting.dto.EmployerProfileResponse ep = employerProfileService.getMyProfile();
            if (ep != null) {
                rating = ep.getRating();
                reviewsCount = ep.getTotalReviews();
            }
        }

        profileViews = user.getId() != null ? 0 : null;

        return UserProfileResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .phone(user.getPhone())
                .userType(user.getUserType())
                .profileCompleted(user.getProfileCompleted())
                .verified(user.getVerified())
                .createdAt(user.getCreatedAt())
                .name(user.getFullName())
                .avatar(user.getAvatar())
                .location(user.getLocation())
                .resume(user.getResume())
                .skills(skills)
                .rating(rating)
                .reviewsCount(reviewsCount)
                .experienceYears(experience)
                .salaryRange(salaryRange)
                .profileViews(profileViews)
                .unreadMessages(0)
                .notificationsCount(0)
                .publicKey(user.getPublicKey())
                .build();
    }

    @Transactional
    public String uploadResume(org.springframework.web.multipart.MultipartFile file) {
        if (file == null || file.isEmpty()) throw new IllegalArgumentException("No file provided");
        try {
            // create uploads dir next to working dir if missing
            java.nio.file.Path uploads = java.nio.file.Paths.get("uploads");
            if (!java.nio.file.Files.exists(uploads)) java.nio.file.Files.createDirectories(uploads);

            String original = file.getOriginalFilename() != null ? file.getOriginalFilename() : "resume";
            String ext = "";
            int i = original.lastIndexOf('.');
            if (i > 0) ext = original.substring(i);
            String filename = java.util.UUID.randomUUID().toString() + ext;
            java.nio.file.Path target = uploads.resolve(filename);
            java.nio.file.Files.copy(file.getInputStream(), target, java.nio.file.StandardCopyOption.REPLACE_EXISTING);

            String url = "/uploads/" + filename;
            User user = getCurrentUser();
            user.setResume(url);
            userRepository.save(user);
            return url;
        } catch (Exception e) {
            throw new RuntimeException("Failed to save resume", e);
        }
    }

    @Transactional
    public String uploadAvatar(org.springframework.web.multipart.MultipartFile file) {
        if (file == null || file.isEmpty()) throw new IllegalArgumentException("No file provided");
        try {
            // simple image content-type check (optional)
            String contentType = file.getContentType() != null ? file.getContentType() : "";
            if (!contentType.startsWith("image/")) {
                throw new IllegalArgumentException("Upload must be an image file");
            }

            java.nio.file.Path uploads = java.nio.file.Paths.get("uploads");
            if (!java.nio.file.Files.exists(uploads)) java.nio.file.Files.createDirectories(uploads);

            String original = file.getOriginalFilename() != null ? file.getOriginalFilename() : "avatar";
            String ext = "";
            int i = original.lastIndexOf('.');
            if (i > 0) ext = original.substring(i);
            String filename = java.util.UUID.randomUUID().toString() + ext;
            java.nio.file.Path target = uploads.resolve(filename);
            java.nio.file.Files.copy(file.getInputStream(), target, java.nio.file.StandardCopyOption.REPLACE_EXISTING);

            String url = "/uploads/" + filename;
            User user = getCurrentUser();
            user.setAvatar(url);
            userRepository.save(user);
            return url;
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Failed to save avatar", e);
        }
    }

    public UserProfileResponse getProfile() {
        User user = getCurrentUser();
        return buildProfileResponse(user);
    }

    // find another user by email (used by messaging "start new conversation")
    public UserProfileResponse findByEmail(String email) {
        User user = userRepository.findByEmail(email).orElseThrow(() -> new IllegalArgumentException("User not found"));
        return buildProfileResponse(user);
    }

    private UserProfileResponse buildProfileResponse(User user) {
        java.util.List<String> skills = null;
        if (user.getUserType() == com.example.maidrecruiting.domain.enums.UserType.MAID) {
            com.example.maidrecruiting.dto.MaidProfileResponse mp = maidProfileService.getProfileForUser(user.getEmail());
            if (mp != null && mp.getSpecializations() != null) {
                skills = mp.getSpecializations();
            }
        }

        // populate rating/reviews/experience/salary from profile tables when available
        java.math.BigDecimal rating = null;
        Integer reviewsCount = null;
        Integer experience = null;
        String salaryRange = null;
        Integer profileViews = null;

        if (user.getUserType() == com.example.maidrecruiting.domain.enums.UserType.MAID) {
            com.example.maidrecruiting.dto.MaidProfileResponse mp = maidProfileService.getProfileForUser(user.getEmail());
            if (mp != null) {
                rating = mp.getRating();
                reviewsCount = mp.getTotalReviews();
                experience = mp.getExperience();
                if (mp.getHourlyRate() != null) {
                    salaryRange = String.format("RWF %s/hr", mp.getHourlyRate().toPlainString());
                }
            }
        } else if (user.getUserType() == com.example.maidrecruiting.domain.enums.UserType.EMPLOYER) {
            com.example.maidrecruiting.dto.EmployerProfileResponse ep = employerProfileService.getProfileForUser(user.getEmail());
            if (ep != null) {
                rating = ep.getRating();
                reviewsCount = ep.getTotalReviews();
            }
        }

        profileViews = user.getId() != null ? 0 : null;

        return UserProfileResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .phone(user.getPhone())
                .userType(user.getUserType())
                .profileCompleted(user.getProfileCompleted())
                .verified(user.getVerified())
                .createdAt(user.getCreatedAt())
                .name(user.getFullName())
                .avatar(user.getAvatar())
                .location(user.getLocation())
                .resume(user.getResume())
                .skills(skills)
                .rating(rating)
                .reviewsCount(reviewsCount)
                .experienceYears(experience)
                .salaryRange(salaryRange)
                .profileViews(profileViews)
                .unreadMessages(0)
                .notificationsCount(0)
                .publicKey(user.getPublicKey())
        .build();
    }

    public void setPublicKey(String key) {
        User me = getCurrentUser();
        me.setPublicKey(key);
        userRepository.save(me);
    }

    public String getPublicKeyById(Integer id) {
        return userRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("User not found")).getPublicKey();
    }

    /**
     * Search users by full name. If query is empty, return a small page of users.
     * Exclude the current user from results.
     */
    public java.util.List<com.example.maidrecruiting.dto.UserProfileResponse> searchUsers(String q) {
        java.util.List<com.example.maidrecruiting.domain.User> users;
        if (q == null || q.trim().length() == 0) {
            // return first 50 users
            users = userRepository.findAll(org.springframework.data.domain.PageRequest.of(0, 50)).getContent();
        } else {
            users = userRepository.findByFullNameContainingIgnoreCase(q.trim());
        }
        final Integer meId = getCurrentUser().getId();
        java.util.List<com.example.maidrecruiting.dto.UserProfileResponse> results = new java.util.ArrayList<>();
        for (com.example.maidrecruiting.domain.User u : users) {
            if (u.getId() != null && u.getId().equals(meId)) continue; // exclude myself
            results.add(UserProfileResponse.builder()
                    .id(u.getId())
                    .name(u.getFullName())
                    .email(u.getEmail())
                    .avatar(u.getAvatar())
                    .build());
        }
        return results;
    }

}
