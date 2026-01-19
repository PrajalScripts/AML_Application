package com.xcelore.Screenig.controller;

import com.xcelore.Screenig.service.PepService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/pep")
@RequiredArgsConstructor
public class DataTrainingController {
    
    private final PepService pepService;
    
    @PostMapping("/upload")
    public ResponseEntity<String> uploadPepData(@RequestParam("file") MultipartFile file) {
        try {
            pepService.processJsonFile(file);

            return ResponseEntity.ok("PEP data processed successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error processing file: " + e.getMessage());
        }
    }
}