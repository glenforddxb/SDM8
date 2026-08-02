package com.cth.sdm.controller;

import com.cth.sdm.model.AuditLog;
import com.cth.sdm.model.Submission;
import com.cth.sdm.repository.AuditLogRepository;
import com.cth.sdm.repository.SubmissionRepository;
import com.cth.sdm.service.SettingService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;

@Controller
@RequestMapping("/submissions")
@RequiredArgsConstructor
@Slf4j
public class SubmissionController {

    private final SubmissionRepository submissionRepository;
    private final AuditLogRepository auditLogRepository;
    private final SettingService settingService;

    @PostMapping("/submit")
    public String submitDocument(
            @RequestParam String appCode,
            @RequestParam String versionNo,
            @RequestParam String documentCode,
            @RequestParam String docId,
            @RequestParam("file") MultipartFile file,
            HttpServletRequest request) {

        String currentUser = SecurityContextHolder.getContext().getAuthentication().getName();
        log.info("Maker {} submitting document deliverable for ID: {}", currentUser, docId);

        if (file.isEmpty()) {
            return "redirect:/?error=Uploaded+file+is+empty";
        }

        try {
            byte[] fileBytes = file.getBytes();
            String filename = file.getOriginalFilename();
            String extension = filename.contains(".") ? filename.substring(filename.lastIndexOf(".") + 1) : "binary";

            Submission submission = Submission.builder()
                    .appCode(appCode.trim().toUpperCase())
                    .versionNo(versionNo.trim())
                    .documentCode(documentCode.trim())
                    .docId(docId)
                    .fileName(filename)
                    .fileType(extension.toUpperCase())
                    .fileData(fileBytes)
                    .makerUsername(currentUser)
                    .status("PENDING") // Submitted by Maker, awaiting Checker approval
                    .checkedByChecker(false) // Checker has not viewed yet
                    .comments("Manually uploaded by Maker: " + currentUser)
                    .build();

            submissionRepository.save(submission);

            // Audit log
            auditLogRepository.save(AuditLog.builder()
                    .username(currentUser)
                    .actionType("MAKER_SUBMISSION")
                    .description("Submitted SDLC deliverable " + filename + " (Code: " + documentCode + ", Version: " + versionNo + ") mapped to Deliverable ID: " + docId)
                    .ipAddress(request.getRemoteAddr())
                    .build());

            // Trigger simulated approver alert if notification toggle is enabled
            if (settingService.isNotificationsEnabled()) {
                log.info("[MOCK SMS/EMAIL ALERT] Alerting Checker approvers: A new document '{}' has been submitted for approval.", filename);
            }

            return "redirect:/?message=Document+submitted+successfully.+Awaiting+Checker+review.";

        } catch (IOException e) {
            log.error("Failed to process file submission", e);
            return "redirect:/?error=File+processing+failed:+" + e.getMessage();
        }
    }

    @GetMapping("/view/{id}")
    public ResponseEntity<byte[]> viewDocument(@PathVariable Long id, HttpServletRequest request) {
        String currentUser = SecurityContextHolder.getContext().getAuthentication().getName();
        log.info("User {} viewing/downloading document ID: {}", currentUser, id);

        Submission submission = submissionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid submission ID: " + id));

        // Mark as checked/viewed by Checker before approving
        if (!Boolean.TRUE.equals(submission.getCheckedByChecker())) {
            submission.setCheckedByChecker(true);
            submissionRepository.save(submission);
        }

        // Log action
        auditLogRepository.save(AuditLog.builder()
                .username(currentUser)
                .actionType("CHECKER_VIEW_DOC")
                .description("Viewer download request of document: " + submission.getFileName() + " for app code " + submission.getAppCode())
                .ipAddress(request.getRemoteAddr())
                .build());

        MediaType mediaType;
        switch (submission.getFileType().toLowerCase()) {
            case "xml" -> mediaType = MediaType.APPLICATION_XML;
            case "pdf" -> mediaType = MediaType.APPLICATION_PDF;
            case "txt" -> mediaType = MediaType.TEXT_PLAIN;
            default -> mediaType = MediaType.APPLICATION_OCTET_STREAM;
        }

        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + submission.getFileName() + "\"")
                .body(submission.getFileData());
    }

    @GetMapping("/approve/{id}")
    public String approveDocument(@PathVariable Long id, HttpServletRequest request) {
        String currentUser = SecurityContextHolder.getContext().getAuthentication().getName();
        log.info("Checker {} attempting to approve document ID: {}", currentUser, id);

        Submission submission = submissionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid submission ID: " + id));

        if (!Boolean.TRUE.equals(submission.getCheckedByChecker())) {
            return "redirect:/?error=Approver+must+view+or+download+the+document+before+approving";
        }

        submission.setStatus("APPROVED");
        submission.setCheckerUsername(currentUser);
        submission.setReviewedAt(LocalDateTime.now());
        submissionRepository.save(submission);

        auditLogRepository.save(AuditLog.builder()
                .username(currentUser)
                .actionType("CHECKER_APPROVE")
                .description("Checker Approved document " + submission.getFileName() + " for deliverable " + submission.getDocId())
                .ipAddress(request.getRemoteAddr())
                .build());

        return "redirect:/?message=Document+approved+successfully";
    }

    @GetMapping("/reject/{id}")
    public String rejectDocument(@PathVariable Long id, HttpServletRequest request) {
        String currentUser = SecurityContextHolder.getContext().getAuthentication().getName();
        log.info("Checker {} attempting to reject document ID: {}", currentUser, id);

        Submission submission = submissionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid submission ID: " + id));

        submission.setStatus("REJECTED");
        submission.setCheckerUsername(currentUser);
        submission.setReviewedAt(LocalDateTime.now());
        submissionRepository.save(submission);

        auditLogRepository.save(AuditLog.builder()
                .username(currentUser)
                .actionType("CHECKER_REJECT")
                .description("Checker Rejected document " + submission.getFileName() + " for deliverable " + submission.getDocId())
                .ipAddress(request.getRemoteAddr())
                .build());

        return "redirect:/?message=Document+rejected+successfully";
    }
}
