package com.xcelore.Screenig.util;

import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@Slf4j
public class ExcelUtils {


    public List<Map<String, String>> readExcelFile(InputStream inputStream) throws IOException {
        try (Workbook workbook = new XSSFWorkbook(inputStream)) {
            return readWorkbook(workbook);
        }
    }

    private List<Map<String, String>> readWorkbook(Workbook workbook) {
        List<Map<String, String>> data = new ArrayList<>();
        Sheet sheet = workbook.getSheetAt(0);
        
        if (sheet.getPhysicalNumberOfRows() == 0) {
            log.warn("Excel sheet is empty");
            return data;
        }

        Row headerRow = sheet.getRow(0);
        List<String> headers = extractHeaders(headerRow);

        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null || isEmptyRow(row, headers.size())) {
                log.info("Encountered empty row at index {}, stopping processing", i);
                break;
            }
            
            Map<String, String> rowData = new HashMap<>();
            for (int j = 0; j < headers.size(); j++) {
                Cell cell = row.getCell(j);
                String header = headers.get(j);
                String value = "birthDate".equals(header) ? formatBirthDate(cell) : getCellValueAsString(cell);
                // Normalize name fields to lowercase
                if (isNameField(header) && value != null) {
                    value = value.toLowerCase().trim();
                }
                rowData.put(header, value);
            }
            data.add(rowData);
        }

        log.info("Read {} rows from Excel file", data.size());
        return data;
    }

    private List<String> extractHeaders(Row headerRow) {
        List<String> headers = new ArrayList<>();
        if (headerRow != null) {
            for (Cell cell : headerRow) {
            headers.add(getCellValueAsString(cell));
            }
        }
        return headers;
    }

    private String getCellValueAsString(Cell cell) {
        if (cell == null) return "";
        
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue();
            case NUMERIC -> String.valueOf(cell.getNumericCellValue());
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            case FORMULA -> cell.getCellFormula();
            default -> "";
        };
    }

    private String formatBirthDate(Cell cell) {
        if (cell == null) return "";
        
        try {
            if (cell.getCellType() == CellType.NUMERIC) {
                if (DateUtil.isCellDateFormatted(cell)) {
                    LocalDate date = cell.getLocalDateTimeCellValue().toLocalDate();
                    return date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                } else {
                    // Handle Excel serial date number
                    double serialDate = cell.getNumericCellValue();
                    LocalDate date = LocalDate.of(1900, 1, 1).plusDays((long) serialDate - 2);
                    return date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                }
            } else if (cell.getCellType() == CellType.STRING) {
                return cell.getStringCellValue();
            }
        } catch (Exception e) {
            log.warn("Failed to format birth date from cell value: {}", cell.getNumericCellValue());
        }
        
        return getCellValueAsString(cell);
    }

    private boolean isNameField(String header) {
        return "name".equals(header) || "shortName".equals(header) || 
               "father".equals(header) || "mother".equals(header) || "spouse".equals(header);
    }
    
    private boolean isEmptyRow(Row row, int headerCount) {
        for (int i = 0; i < headerCount; i++) {
            Cell cell = row.getCell(i);
            String value = getCellValueAsString(cell);
            if (value != null && !value.trim().isEmpty()) {
                return false;
            }
        }
        return true;
    }
}