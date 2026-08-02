package com.cth.sdm.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "sdm_submissions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Submission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "app_code", nullable = false, length = 3)
    private String appCode; // 3 Character Application Code

    @Column(name = "version_no", nullable = false, length = 50)
    private String versionNo;

    @Column(name = "document_code", nullable = false, length = 100)
    private String documentCode;

    @Column(name = "doc_id", nullable = false, length = 50)
    private String docId; // mapped to Deliverable.docId (P001, etc.)

    @Column(name = "file_name", nullable = false, length = 255)
    private String fileName;

    @Column(name = "file_type", nullable = false, length = 100)
    private String fileType; // Word, Excel, PowerPoint, XML, PDF, etc.

    @Lob
    @Column(name = "file_data")
    private byte[] fileData;

    @Column(name = "maker_username", nullable = false, length = 100)
    private String makerUsername;

    @Column(name = "checker_username", length = 100)
    private String checkerUsername;

    @Column(length = 50)
    private String status = "PENDING"; // PENDING, APPROVED, REJECTED, AUTO_PROCESSED

    @Column(name = "checked_by_checker")
    private Boolean checkedByChecker = false;

    @Column(length = 1000)
    private String comments;

    @Column(name = "submitted_at")
    private LocalDateTime submittedAt = LocalDateTime.now();

    @Column(name = "reviewed_at")
    private LocalDateTime reviewedAt;
}
