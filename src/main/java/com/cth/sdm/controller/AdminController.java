package com.cth.sdm.controller;

import com.cth.sdm.model.AuditLog;
import com.cth.sdm.model.Deliverable;
import com.cth.sdm.repository.AuditLogRepository;
import com.cth.sdm.repository.DeliverableRepository;
import com.cth.sdm.repository.UserRepository;
import com.cth.sdm.service.SettingService;
import com.cth.sdm.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
@Slf4j
public class AdminController {

    private final UserService userService;
    private final SettingService settingService;
    private final AuditLogRepository auditLogRepository;

    @GetMapping("/users")
    public String listUsers(Model model) {
        model.addAttribute("appName", settingService.getApplicationName());
        model.addAttribute("users", userService.findAllUsers());
        return "users";
    }

    @GetMapping("/users/lock/{username}")
    public String lockUser(@PathVariable String username) {
        userService.updateUserStatus(username, true);
        return "redirect:/admin/users";
    }

    @GetMapping("/users/unlock/{username}")
    public String unlockUser(@PathVariable String username) {
        userService.updateUserStatus(username, false);
        return "redirect:/admin/users";
    }

    @PostMapping("/users/reset-password")
    public String resetUserPassword(@RequestParam String username, @RequestParam String newPassword) {
        userService.resetPasswordAdmin(username, newPassword);
        return "redirect:/admin/users";
    }
}
