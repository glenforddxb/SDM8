package com.cth.sdm.controller;

import com.cth.sdm.service.DocumentExportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/export")
@RequiredArgsConstructor
@Slf4j
public class ExportController {

    private final DocumentExportService exportService;

    @GetMapping("/word")
    public ResponseEntity<byte[]> downloadWordSpec() {
        try {
            byte[] fileBytes = exportService.exportFunctionalSpecWord();
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"SDM_Functional_Specification.docx\"")
                    .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.wordprocessingml.document"))
                    .body(fileBytes);
        } catch (Exception e) {
            log.error("Failed to generate Word Spec", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/excel")
    public ResponseEntity<byte[]> downloadExcelSpec() {
        try {
            byte[] fileBytes = exportService.exportFunctionalSpecExcel();
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"SDM_SDLC_Compliance_Matrix.xlsx\"")
                    .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                    .body(fileBytes);
        } catch (Exception e) {
            log.error("Failed to generate Excel Spec", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/powerpoint")
    public ResponseEntity<byte[]> downloadPowerPointSpec() {
        try {
            byte[] fileBytes = exportService.exportFunctionalSpecPowerPoint();
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"SDM_Walkthrough_Presentation.pptx\"")
                    .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.presentationml.presentation"))
                    .body(fileBytes);
        } catch (Exception e) {
            log.error("Failed to generate PowerPoint Spec", e);
            return ResponseEntity.internalServerError().build();
        }
    }
}
