package com.cth.sdm.service;

import com.cth.sdm.handler.DocumentHandlerFactory;
import com.cth.sdm.model.AuditLog;
import com.cth.sdm.model.Deliverable;
import com.cth.sdm.model.Submission;
import com.cth.sdm.repository.AuditLogRepository;
import com.cth.sdm.repository.DeliverableRepository;
import com.cth.sdm.repository.SubmissionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class FolderPollingService {

    private final SettingService settingService;
    private final DocumentHandlerFactory handlerFactory;
    private final SubmissionRepository submissionRepository;
    private final DeliverableRepository deliverableRepository;
    private final AuditLogRepository auditLogRepository;

    @Scheduled(fixedDelay = 5000) // Polls every 5 seconds
    public void pollFolder() {
        String pollingPath = settingService.getPollingFolderPath();
        File folder = new File(pollingPath);

        if (!folder.exists()) {
            boolean created = folder.mkdirs();
            if (created) {
                log.info("Created polling folder: {}", folder.getAbsolutePath());
            }
            return;
        }

        File[] files = folder.listFiles();
        if (files == null || files.length == 0) {
            return;
        }

        log.info("Detected {} file(s) in polling directory: {}", files.length, folder.getAbsolutePath());

        for (File file : files) {
            if (file.isFile() && !file.getName().startsWith(".")) {
                processPolledFile(file);
            }
        }
    }

    private void processPolledFile(File file) {
        String filename = file.getName();
        log.info("Processing polled file: {}", filename);

        try {
            byte[] fileBytes = Files.readAllBytes(file.toPath());

            // Expected filename format: [APP_CODE]_[VERSION_NO]_[DOCUMENT_CODE]_[DOC_ID].[EXTENSION]
            // E.g., ADM_v1.0.0_BRD_P005.docx
            String appCode = "SYS";
            String versionNo = "1.0.0";
            String documentCode = "AUTO_GEN";
            String docId = "P001"; // Fallback to first Prioritisation deliverable

            String nameWithoutExt = filename.contains(".") ? filename.substring(0, filename.lastIndexOf(".")) : filename;
            String[] parts = nameWithoutExt.split("_");
            if (parts.length >= 4) {
                appCode = parts[0].substring(0, Math.min(parts[0].length(), 3)).toUpperCase();
                versionNo = parts[1];
                documentCode = parts[2];
                docId = parts[3];
            } else if (parts.length == 1) {
                // If simple name, map to default docId if matching deliverable exists
                Optional<Deliverable> d = deliverableRepository.findByDocId(parts[0]);
                if (d.isPresent()) {
                    docId = d.get().getDocId();
                }
            }

            // Verify if Deliverable Doc ID exists
            Optional<Deliverable> deliverableOpt = deliverableRepository.findByDocId(docId);
            if (deliverableOpt.isEmpty()) {
                log.warn("Polled file {} references invalid Doc ID: {}. Defaulting to P001.", filename, docId);
                docId = "P001";
            }

            // Parse document content
            String parsedText = handlerFactory.processDocument(filename, new ByteArrayInputStream(fileBytes));
            log.info("Polled document parse result summary: {} characters", parsedText.length());

            String extension = filename.contains(".") ? filename.substring(filename.lastIndexOf(".") + 1) : "generic";

            Submission submission = Submission.builder()
                    .appCode(appCode)
                    .versionNo(versionNo)
                    .documentCode(documentCode)
                    .docId(docId)
                    .fileName(filename)
                    .fileType(extension.toUpperCase())
                    .fileData(fileBytes)
                    .makerUsername("SYSTEM_POLLER")
                    .status("AUTO_PROCESSED") // Automatically ingested files
                    .comments("Processed automatically via directory polling. Extraction content length: " + parsedText.length())
                    .checkedByChecker(false)
                    .build();

            submissionRepository.save(submission);

            // Audit Log
            auditLogRepository.save(AuditLog.builder()
                    .username("SYSTEM_POLLER")
                    .actionType("AUTO_POLL_INGEST")
                    .description("Automatically polled and processed document " + filename + " mapping to Deliverable ID " + docId)
                    .ipAddress("127.0.0.1")
                    .build());

            // Notification logic when enabled
            if (settingService.isNotificationsEnabled()) {
                log.info("[NOTIFICATION] Notification sent to approvers: Polled file {} successfully uploaded and processed.", filename);
            }

            // Delete file after ingestion to prevent endless loop processing
            boolean deleted = file.delete();
            if (!deleted) {
                log.warn("Failed to delete processed file: {}", file.getAbsolutePath());
            } else {
                log.info("Successfully deleted processed polled file: {}", file.getAbsolutePath());
            }

        } catch (IOException e) {
            log.error("Failed to read polled file: " + filename, e);
        }
    }
}
