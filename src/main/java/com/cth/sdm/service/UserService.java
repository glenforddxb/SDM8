package com.cth.sdm.service;

import com.cth.sdm.model.AuditLog;
import com.cth.sdm.model.User;
import com.cth.sdm.repository.AuditLogRepository;
import com.cth.sdm.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final AuditLogRepository auditLogRepository;
    private final PasswordEncoder passwordEncoder;
    private final SettingService settingService;

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public List<User> findAllUsers() {
        return userRepository.findAll();
    }

    @Transactional
    public User registerUser(String username, String password, String fullName, String role) {
        log.info("Registering user: {}", username);
        if (userRepository.findByUsername(username).isPresent()) {
            throw new IllegalArgumentException("Username already exists");
        }

        User user = User.builder()
                .username(username)
                .password(passwordEncoder.encode(password))
                .fullName(fullName)
                .role(role != null ? role.toUpperCase() : "MAKER")
                .failedAttempts(0)
                .accountLocked(false)
                .passwordUpdatedAt(LocalDateTime.now())
                .createdAt(LocalDateTime.now())
                .build();

        User savedUser = userRepository.save(user);

        // Audit Log
        auditLogRepository.save(AuditLog.builder()
                .username("SYSTEM")
                .actionType("USER_REGISTER")
                .description("Successfully registered user account: " + username + " with role " + role)
                .ipAddress("127.0.0.1")
                .build());

        return savedUser;
    }

    @Transactional
    public void updateUserStatus(String username, boolean locked) {
        log.info("Updating status for user {}: locked={}", username, locked);
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + username));
        user.setAccountLocked(locked);
        if (!locked) {
            user.setFailedAttempts(0);
        }
        userRepository.save(user);

        auditLogRepository.save(AuditLog.builder()
                .username("ADMIN")
                .actionType(locked ? "USER_LOCK" : "USER_UNLOCK")
                .description("Updated lock status for user: " + username + " to locked=" + locked)
                .ipAddress("127.0.0.1")
                .build());
    }

    @Transactional
    public String initiatePasswordReset(String username) {
        log.info("Initiating password reset for user: {}", username);
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + username));

        String token = UUID.randomUUID().toString();
        user.setPasswordResetToken(token);
        user.setPasswordResetExpiry(LocalDateTime.now().plusHours(1)); // Valid for 1 hour
        userRepository.save(user);

        auditLogRepository.save(AuditLog.builder()
                .username(username)
                .actionType("PASS_RESET_INIT")
                .description("Initiated password reset process for user: " + username)
                .ipAddress("127.0.0.1")
                .build());

        // Simulated notifications when account is maintained/reset
        if (settingService.isNotificationsEnabled()) {
            log.info("[NOTIFICATION] Sent SMS/Email containing password reset token {} to user {}", token, username);
        }

        return token;
    }

    @Transactional
    public void completePasswordReset(String token, String newPassword) {
        log.info("Completing password reset using token");
        User user = userRepository.findByPasswordResetToken(token)
                .orElseThrow(() -> new IllegalArgumentException("Invalid password reset token"));

        if (user.getPasswordResetExpiry().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Password reset token has expired");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        user.setPasswordResetToken(null);
        user.setPasswordResetExpiry(null);
        user.setPasswordUpdatedAt(LocalDateTime.now());
        user.setAccountLocked(false);
        user.setFailedAttempts(0);
        userRepository.save(user);

        auditLogRepository.save(AuditLog.builder()
                .username(user.getUsername())
                .actionType("PASS_RESET_COMPLETE")
                .description("Successfully completed password reset for user: " + user.getUsername())
                .ipAddress("127.0.0.1")
                .build());
    }

    @Transactional
    public void resetPasswordAdmin(String username, String newPassword) {
        log.info("Admin resetting password for user: {}", username);
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + username));

        user.setPassword(passwordEncoder.encode(newPassword));
        user.setPasswordUpdatedAt(LocalDateTime.now());
        userRepository.save(user);

        auditLogRepository.save(AuditLog.builder()
                .username("ADMIN")
                .actionType("ADMIN_RESET_PASS")
                .description("Admin reset password for user: " + username)
                .ipAddress("127.0.0.1")
                .build());
    }

    public boolean isPasswordExpired(User user) {
        int expiryDays = settingService.getPasswordExpirationDays();
        LocalDateTime expiryDate = user.getPasswordUpdatedAt().plusDays(expiryDays);
        return LocalDateTime.now().isAfter(expiryDate);
    }
}
