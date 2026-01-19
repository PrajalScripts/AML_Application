package com.xcelore.Screenig.controller;

import com.xcelore.Screenig.service.ExcelToQdrantService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/excel")
@RequiredArgsConstructor
@Slf4j
public class ExcelProcessingController {

    private final ExcelToQdrantService excelToQdrantService;

    @PostMapping("/upload")
    public ResponseEntity<String> uploadExcel(@RequestParam("file") MultipartFile file) {
        try {
            excelToQdrantService.processExcelFile(file.getInputStream());
            return ResponseEntity.ok("PEP Excel file processed and inserted to Qdrant successfully");
        } catch (IllegalArgumentException e) {
            log.error("Header validation failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body("Header validation error: " + e.getMessage());
        } catch (IOException e) {
            log.error("Error processing Excel file: {}", e.getMessage());
            return ResponseEntity.badRequest().body("Error processing file: " + e.getMessage());
        }
    }
}