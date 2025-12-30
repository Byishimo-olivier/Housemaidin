package com.example.maidrecruiting.controller;

import com.example.maidrecruiting.dto.UpdateUserRequest;
import com.example.maidrecruiting.dto.UserProfileResponse;
import com.example.maidrecruiting.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(UserController.class);
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserProfileResponse> me() {
        return ResponseEntity.ok(userService.getProfile());
    }

    @PutMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserProfileResponse> update(@Valid @RequestBody UpdateUserRequest req) {
        log.debug("Received update profile request: {}", req);
        return ResponseEntity.ok(userService.updateProfile(req));
    }

    @GetMapping("/by-email")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserProfileResponse> byEmail(@RequestParam String email) {
        return ResponseEntity.ok(userService.findByEmail(email));
    }

    @PostMapping(value = "/me/resume")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> uploadResume(@org.springframework.web.bind.annotation.RequestParam("file") org.springframework.web.multipart.MultipartFile file) {
        String url = userService.uploadResume(file);
        return ResponseEntity.ok(java.util.Collections.singletonMap("url", url));
    }

    @PostMapping(value = "/me/avatar")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> uploadAvatar(@org.springframework.web.bind.annotation.RequestParam("file") org.springframework.web.multipart.MultipartFile file) {
        String url = userService.uploadAvatar(file);
        return ResponseEntity.ok(java.util.Collections.singletonMap("url", url));
    }

    @GetMapping("/{id}/public-key")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> getPublicKey(@PathVariable Integer id) {
        return ResponseEntity.ok(java.util.Collections.singletonMap("publicKey", userService.getPublicKeyById(id)));
    }

    @PutMapping("/me/public-key")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> setMyPublicKey(@RequestBody java.util.Map<String, String> body) {
        String key = body.get("publicKey");
        userService.setPublicKey(key);
        return ResponseEntity.ok(java.util.Collections.singletonMap("publicKey", key));
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<java.util.List<com.example.maidrecruiting.dto.UserProfileResponse>> listUsers(@RequestParam(required = false, name = "search") String search) {
        return ResponseEntity.ok(userService.searchUsers(search));
    }
}
