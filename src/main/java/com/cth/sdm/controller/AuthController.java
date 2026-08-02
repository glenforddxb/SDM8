package com.cth.sdm.controller;

import com.cth.sdm.model.AuditLog;
import com.cth.sdm.model.User;
import com.cth.sdm.repository.AuditLogRepository;
import com.cth.sdm.service.SettingService;
import com.cth.sdm.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@Controller
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final UserService userService;
    private final SettingService settingService;
    private final AuditLogRepository auditLogRepository;

    @GetMapping("/login")
    public String login(Model model) {
        model.addAttribute("appName", settingService.getApplicationName());
        return "login";
    }

    @GetMapping("/register")
    public String registerForm() {
        return "register";
    }

    @PostMapping("/register")
    public String registerSubmit(@RequestParam String username,
                                 @RequestParam String password,
                                 @RequestParam String fullName,
                                 @RequestParam String role,
                                 Model model) {
        try {
            userService.registerUser(username, password, fullName, role);
            model.addAttribute("message", "Registration successful. Please log in.");
            model.addAttribute("appName", settingService.getApplicationName());
            return "login";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "register";
        }
    }

    @GetMapping("/reset-password")
    public String resetPasswordForm() {
        return "reset-password";
    }

    @PostMapping("/reset-password/request")
    public String resetPasswordRequest(@RequestParam String username, Model model) {
        try {
            String token = userService.initiatePasswordReset(username);
            model.addAttribute("message", "Password reset token generated (For Demo, check system log): " + token);
            model.addAttribute("token", token);
            model.addAttribute("step", "verify");
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
        }
        return "reset-password";
    }

    @PostMapping("/reset-password/complete")
    public String resetPasswordComplete(@RequestParam String token,
                                        @RequestParam String password,
                                        Model model) {
        try {
            userService.completePasswordReset(token, password);
            model.addAttribute("message", "Password updated successfully. Please log in.");
            model.addAttribute("appName", settingService.getApplicationName());
            return "login";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("token", token);
            model.addAttribute("step", "verify");
            return "reset-password";
        }
    }
}
