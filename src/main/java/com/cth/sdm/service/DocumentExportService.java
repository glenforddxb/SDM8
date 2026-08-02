package com.cth.sdm.service;

import com.cth.sdm.model.AuditLog;
import com.cth.sdm.model.Deliverable;
import com.cth.sdm.repository.AuditLogRepository;
import com.cth.sdm.repository.DeliverableRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.xwpf.usermodel.*;
import org.apache.poi.xssf.usermodel.*;
import org.apache.poi.xslf.usermodel.*;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class DocumentExportService {

    private final DeliverableRepository deliverableRepository;
    private final AuditLogRepository auditLogRepository;

    public byte[] exportFunctionalSpecWord() throws Exception {
        log.info("Generating professional Functional Specification Word document (.docx)");
        try (XWPFDocument document = new XWPFDocument();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            // Header/Title
            XWPFParagraph title = document.createParagraph();
            title.setAlignment(ParagraphAlignment.CENTER);
            XWPFRun titleRun = title.createRun();
            titleRun.setText("FUNCTIONAL SPECIFICATION & WALKTHROUGH");
            titleRun.setBold(true);
            titleRun.setFontSize(22);
            titleRun.setFontFamily("Arial");
            titleRun.setColor("1A365D");

            // Subtitle
            XWPFParagraph subtitle = document.createParagraph();
            subtitle.setAlignment(ParagraphAlignment.CENTER);
            XWPFRun subtitleRun = subtitle.createRun();
            subtitleRun.setText("Software Development Document Environment");
            subtitleRun.setItalic(true);
            subtitleRun.setFontSize(14);

            // Intro Heading
            XWPFParagraph introHeading = document.createParagraph();
            XWPFRun introHeadingRun = introHeading.createRun();
            introHeadingRun.setText("1. Project Executive Overview & Walkthrough");
            introHeadingRun.setBold(true);
            introHeadingRun.setFontSize(14);
            introHeadingRun.addBreak();

            XWPFParagraph body1 = document.createParagraph();
            XWPFRun bodyRun = body1.createRun();
            bodyRun.setText("The Software Development Document Environment is a highly configurable, multi-platform enterprise compliance application designed to ingest, process, and track the status of mandatory deliverables throughout the 7 key phases of the Software Development Life Cycle (SDLC).");
            bodyRun.addBreak();
            bodyRun.addBreak();
            bodyRun.setText("This walkthrough document is dynamically generated to serve as an industry-standard technical handbook, outlining system integration parameters, authentication gateways (Active Directory & local DB routing), directory polling handlers, and Maker-Checker verification stages.");

            // Mapped Deliverables Heading
            XWPFParagraph delHeading = document.createParagraph();
            XWPFRun delHeadingRun = delHeading.createRun();
            delHeadingRun.setText("2. Core SDLC Mapped Deliverables Grid (74 Unique Document Specifications)");
            delHeadingRun.setBold(true);
            delHeadingRun.setFontSize(14);
            delHeadingRun.addBreak();

            // Table of SDLC Deliverables
            List<Deliverable> deliverables = deliverableRepository.findAll();
            XWPFTable table = document.createTable();
            XWPFTableRow headerRow = table.getRow(0);
            headerRow.getCell(0).setText("ID");
            headerRow.addNewTableCell().setText("SDLC Phase");
            headerRow.addNewTableCell().setText("Deliverable Title");
            headerRow.addNewTableCell().setText("Technical Specification");

            for (Deliverable d : deliverables) {
                XWPFTableRow row = table.createRow();
                row.getCell(0).setText(d.getDocId());
                row.getCell(1).setText(d.getPhase());
                row.getCell(2).setText(d.getDocTitle());
                row.getCell(3).setText(d.getDocDescription());
            }

            // JUnit Test Cases Specification Section
            XWPFParagraph testHeading = document.createParagraph();
            testHeading.setPageBreak(true);
            XWPFRun testHeadingRun = testHeading.createRun();
            testHeadingRun.setText("3. Quality Assurance & JUnit Test Cases");
            testHeadingRun.setBold(true);
            testHeadingRun.setFontSize(14);
            testHeadingRun.addBreak();

            XWPFParagraph testBody = document.createParagraph();
            XWPFRun testBodyRun = testBody.createRun();
            testBodyRun.setText("To ensure zero regressions, a rigorous suite of JUnit 5 test cases is executed for every code change. Below is the technical summary of active test suites:");
            testBodyRun.addBreak();
            testBodyRun.addBreak();
            testBodyRun.setText("- FolderPollingServiceTest: Assures folder ingestion engine, automatic sequence metadata assignment, and document extraction.\n");
            testBodyRun.setText("- CustomAuthenticationProviderTest: Verifies local credential hashing, dynamic Windows Active Directory LDAP simulation toggles, account lockout thresholds, and user state locks.");

            document.write(out);
            return out.toByteArray();
        }
    }

    public byte[] exportFunctionalSpecExcel() throws Exception {
        log.info("Generating professional SDLC deliverables Matrix Excel workbook (.xlsx)");
        try (XSSFWorkbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            XSSFSheet sheet = workbook.createSheet("SDLC Compliance Matrix");

            // Fonts & Styles
            XSSFFont headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());
            headerFont.setFontHeightInPoints((short) 11);

            XSSFCellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFillForegroundColor(new XSSFColor(new java.awt.Color(15, 23, 42), null));
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setFont(headerFont);
            headerStyle.setBorderBottom(BorderStyle.MEDIUM);

            // Title Row
            XSSFRow titleRow = sheet.createRow(0);
            XSSFCell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("SOFTWARE DEVELOPMENT DOCUMENT ENVIRONMENT - SDLC MATRIX");
            XSSFFont titleFont = workbook.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 14);
            XSSFCellStyle titleStyle = workbook.createCellStyle();
            titleStyle.setFont(titleFont);
            titleCell.setCellStyle(titleStyle);

            // Headers
            XSSFRow headerRow = sheet.createRow(2);
            String[] headers = {"Deliverable ID", "Phase Group", "Document Deliverable Title", "Operational Description"};
            for (int i = 0; i < headers.length; i++) {
                XSSFCell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // Populate data
            List<Deliverable> deliverables = deliverableRepository.findAll();
            int rowIdx = 3;
            for (Deliverable d : deliverables) {
                XSSFRow row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(d.getDocId());
                row.createCell(1).setCellValue(d.getPhase());
                row.createCell(2).setCellValue(d.getDocTitle());
                row.createCell(3).setCellValue(d.getDocDescription());
            }

            // Sheet 2: Audit Logs
            XSSFSheet logSheet = workbook.createSheet("Security System Logs");
            XSSFRow logHeaderRow = logSheet.createRow(0);
            String[] logHeaders = {"Log ID", "User Initiator", "Action Event", "IP Location", "Activity Details"};
            for (int i = 0; i < logHeaders.length; i++) {
                XSSFCell cell = logHeaderRow.createCell(i);
                cell.setCellValue(logHeaders[i]);
                cell.setCellStyle(headerStyle);
            }

            List<AuditLog> logs = auditLogRepository.findAll();
            int logRowIdx = 1;
            for (AuditLog log : logs) {
                XSSFRow row = logSheet.createRow(logRowIdx++);
                row.createCell(0).setCellValue(log.getId());
                row.createCell(1).setCellValue(log.getUsername());
                row.createCell(2).setCellValue(log.getActionType());
                row.createCell(3).setCellValue(log.getIpAddress());
                row.createCell(4).setCellValue(log.getDescription());
            }

            // Auto-size columns
            for (int i = 0; i < 4; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(out);
            return out.toByteArray();
        }
    }

    public byte[] exportFunctionalSpecPowerPoint() throws Exception {
        log.info("Generating professional Walkthrough PowerPoint deck (.pptx)");
        try (XMLSlideShow ppt = new XMLSlideShow();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            // Slide 1: Title Slide
            XSLFSlide slide1 = ppt.createSlide();
            XSLFTextBox titleBox = slide1.createTextBox();
            titleBox.setAnchor(new java.awt.Rectangle(50, 150, 600, 150));
            XSLFTextParagraph p1 = titleBox.addNewTextParagraph();
            XSLFTextRun r1 = p1.addNewTextRun();
            r1.setText("Software Development Document Environment");
            r1.setBold(true);
            r1.setFontSize(36.0);
            r1.setFontColor(new java.awt.Color(30, 58, 138));

            XSLFTextParagraph p2 = titleBox.addNewTextParagraph();
            XSLFTextRun r2 = p2.addNewTextRun();
            r2.setText("Compliance Engine Walkthrough & Specs");
            r2.setItalic(true);
            r2.setFontSize(20.0);

            // Slide 2: Core Architecture Specifications
            XSLFSlide slide2 = ppt.createSlide();
            XSLFTextBox bodyBox = slide2.createTextBox();
            bodyBox.setAnchor(new java.awt.Rectangle(50, 50, 600, 400));
            XSLFTextParagraph bp = bodyBox.addNewTextParagraph();
            XSLFTextRun br = bp.addNewTextRun();
            br.setText("Core Architecture & Deliverables map");
            br.setBold(true);
            br.setFontSize(24.0);
            br.setFontColor(new java.awt.Color(30, 58, 138));

            XSLFTextParagraph bp2 = bodyBox.addNewTextParagraph();
            XSLFTextRun br2 = bp2.addNewTextRun();
            br2.setText("\n• Extensible Document Ingestion Engine supporting Excel, Word, PPT, XML, and PDF.\n" +
                    "• Complete 7 Phase SDLC map mapping 74 deliverables from Prioritisation to Deployment.\n" +
                    "• Maker-Checker flow enforcing verifier review prior to milestone approvals.\n" +
                    "• Flexible Database routing Supporting H2, Oracle, PostgreSQL, and SQL Server out-of-the-box.");
            br2.setFontSize(16.0);

            ppt.write(out);
            return out.toByteArray();
        }
    }
}
