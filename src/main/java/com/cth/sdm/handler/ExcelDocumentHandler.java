package com.cth.sdm.handler;

import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Component;

import java.io.InputStream;

@Component
public class ExcelDocumentHandler implements DocumentHandler {

    @Override
    public boolean supports(String fileExtension) {
        return "xlsx".equalsIgnoreCase(fileExtension) || "xls".equalsIgnoreCase(fileExtension);
    }

    @Override
    public String extractMetadataAndText(InputStream inputStream) throws Exception {
        StringBuilder sb = new StringBuilder();
        try (Workbook workbook = new XSSFWorkbook(inputStream)) {
            sb.append("Excel Document (Sheets: ").append(workbook.getNumberOfSheets()).append(")\n");
            for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
                Sheet sheet = workbook.getSheetAt(i);
                sb.append("Sheet: ").append(sheet.getSheetName()).append("\n");
                int rowCount = 0;
                for (Row row : sheet) {
                    if (rowCount++ > 100) break; // limit to first 100 rows for preview performance
                    for (Cell cell : row) {
                        switch (cell.getCellType()) {
                            case STRING -> sb.append(cell.getStringCellValue()).append(" | ");
                            case NUMERIC -> sb.append(cell.getNumericCellValue()).append(" | ");
                            case BOOLEAN -> sb.append(cell.getBooleanCellValue()).append(" | ");
                            default -> {}
                        }
                    }
                    sb.append("\n");
                }
            }
        }
        return sb.toString();
    }

    @Override
    public String getFileTypeDescription() {
        return "Excel Spreadsheet";
    }
}
