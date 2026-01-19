package com.xcelore.Screenig.util;

import com.xcelore.Screenig.dto.SearchResult;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

public class ExcelExportUtil {
    
    private static final String[] HEADERS = {"PEP ID", "Name", "Short Name", "Father", "Mother", "Spouse", "Overall Score", "Match Explanation"};
    
    public static byte[] exportToExcel(List<SearchResult> results) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Search Results");
            
            createHeaderRow(sheet);
            createDataRows(sheet, results);
            autoSizeColumns(sheet);
            
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }
    
    private static void createHeaderRow(Sheet sheet) {
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < HEADERS.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(HEADERS[i]);
        }
    }
    
    private static void createDataRows(Sheet sheet, List<SearchResult> results) {
        for (int i = 0; i < results.size(); i++) {
            Row row = sheet.createRow(i + 1);
            SearchResult result = results.get(i);
            
            row.createCell(0).setCellValue(result.getPepId());
            row.createCell(1).setCellValue(result.getName());
            row.createCell(2).setCellValue(result.getShortName());
            row.createCell(3).setCellValue(result.getFather());
            row.createCell(4).setCellValue(result.getMother());
            row.createCell(5).setCellValue(result.getSpouse());
            row.createCell(6).setCellValue(result.getOverallScore());
            row.createCell(7).setCellValue(result.getMatchExplanation());
        }
    }
    
    private static void autoSizeColumns(Sheet sheet) {
        for (int i = 0; i < HEADERS.length; i++) {
            sheet.autoSizeColumn(i);
        }
    }
}