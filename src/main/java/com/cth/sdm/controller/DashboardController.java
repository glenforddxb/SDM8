package com.cth.sdm.controller;

import com.cth.sdm.model.AuditLog;
import com.cth.sdm.model.Deliverable;
import com.cth.sdm.model.Submission;
import com.cth.sdm.repository.AuditLogRepository;
import com.cth.sdm.repository.DeliverableRepository;
import com.cth.sdm.repository.SubmissionRepository;
import com.cth.sdm.service.SettingService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequiredArgsConstructor
@Slf4j
public class DashboardController {

    private final SettingService settingService;
    private final DeliverableRepository deliverableRepository;
    private final SubmissionRepository submissionRepository;
    private final AuditLogRepository auditLogRepository;

    private static final List<String> PHASES = Arrays.asList(
            "Prioritisation", "Pre-project", "Analysis", "Design", "Build", "Testing", "Deployment"
    );

    @GetMapping("/")
    public String dashboard(
            @RequestParam(required = false) String activePhase,
            @RequestParam(required = false) String filterAppCode,
            Model model) {

        String appName = settingService.getApplicationName();
        model.addAttribute("appName", appName);
        model.addAttribute("ldapEnabled", settingService.isLdapEnabled());
        model.addAttribute("mfaEnabled", settingService.isMfaEnabled());
        model.addAttribute("notificationsEnabled", settingService.isNotificationsEnabled());
        model.addAttribute("pollingFolderPath", settingService.getPollingFolderPath());

        // Standard Phase Navigation
        String currentPhase = (activePhase == null || !PHASES.contains(activePhase)) ? "Prioritisation" : activePhase;
        model.addAttribute("phases", PHASES);
        model.addAttribute("activePhase", currentPhase);

        // Filter App Code
        model.addAttribute("filterAppCode", filterAppCode);

        // Fetch All Deliverables
        List<Deliverable> allDeliverables = deliverableRepository.findAll();
        model.addAttribute("allDeliverables", allDeliverables);
        model.addAttribute("totalDeliverablesCount", allDeliverables.size());

        // Filter Deliverables in current phase
        List<Deliverable> deliverablesInPhase = deliverableRepository.findByPhaseOrderByDocIdAsc(currentPhase);
        model.addAttribute("deliverablesInPhase", deliverablesInPhase);

        // Fetch submissions
        List<Submission> submissions;
        if (filterAppCode != null && !filterAppCode.trim().isEmpty()) {
            submissions = submissionRepository.findByAppCodeOrderBySubmittedAtDesc(filterAppCode.trim().toUpperCase());
        } else {
            submissions = submissionRepository.findAllByOrderBySubmittedAtDesc();
        }

        // Group submissions by Doc ID for the front-end layout
        Map<String, List<Submission>> submissionsMap = submissions.stream()
                .collect(Collectors.groupingBy(Submission::getDocId));
        model.addAttribute("submissionsMap", submissionsMap);

        // Stat counts
        model.addAttribute("submissionsCount", submissions.size());
        long pendingCount = submissions.stream().filter(s -> "PENDING".equals(s.getStatus())).count();
        model.addAttribute("pendingCount", pendingCount);

        return "dashboard";
    }

    @PostMapping("/settings/save")
    public String saveSettings(
            @RequestParam String appName,
            @RequestParam String pollingFolderPath,
            @RequestParam(required = false) String ldapEnabled,
            @RequestParam(required = false) String notificationsEnabled,
            HttpServletRequest request) {

        String currentUser = SecurityContextHolder.getContext().getAuthentication().getName();
        log.info("Saving settings requested by: {}", currentUser);

        settingService.saveSetting("app_name", appName);
        settingService.saveSetting("polling_folder_path", pollingFolderPath);
        settingService.saveSetting("ldap_enabled", String.valueOf("true".equals(ldapEnabled)));
        settingService.saveSetting("notifications_enabled", String.valueOf("true".equals(notificationsEnabled)));

        // Audit Log
        auditLogRepository.save(AuditLog.builder()
                .username(currentUser)
                .actionType("SETTINGS_UPDATE")
                .description("Updated global configurations. App Name: " + appName + ", Polling Folder: " + pollingFolderPath)
                .ipAddress(request.getRemoteAddr())
                .build());

        return "redirect:/?message=Settings+saved+successfully";
    }

    @GetMapping("/audit-logs")
    public String auditLogs(Model model) {
        model.addAttribute("appName", settingService.getApplicationName());
        model.addAttribute("logs", auditLogRepository.findAllByOrderByCreatedAtDesc());
        return "audit_logs";
    }
}
