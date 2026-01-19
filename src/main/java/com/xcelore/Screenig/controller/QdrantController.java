package com.xcelore.Screenig.controller;

import com.xcelore.Screenig.document.PepDocument;
import com.xcelore.Screenig.response.GenericResponse;
import com.xcelore.Screenig.service.QdrantService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/pep")
@RequiredArgsConstructor
@Slf4j
public class QdrantController {

    private final QdrantService qdrantService;

    @PostMapping("/add")
    public ResponseEntity<GenericResponse<String>> insertDoc(@RequestBody PepDocument document) {
        try {
            // Generate pepId if not provided
            if (document.getPepId() == null || document.getPepId().trim().isEmpty()) {
                document.setPepId("PEP-" + UUID.randomUUID().toString().substring(0, 8));
            }
            
            // Normalize name fields before insertion
            normalizeNameFields(document);
            
            // Insert into Qdrant
            qdrantService.insertPep(document);
            
            return ResponseEntity.ok(GenericResponse.<String>builder()
                    .success(true)
                    .message("Record added successfully")
                    .data(document.getPepId())
                    .build());
        } catch (Exception e) {
            log.error("Failed to add PEP record", e);
            return ResponseEntity.ok(GenericResponse.<String>builder()
                    .success(false)
                    .message("Failed to add record: " + e.getMessage())
                    .build());
        }
    }

    private void normalizeNameFields(PepDocument document) {
        if (document.getName() != null) document.setName(document.getName().toLowerCase().trim());
        if (document.getShortName() != null) document.setShortName(document.getShortName().toLowerCase().trim());
        if (document.getFather() != null) document.setFather(document.getFather().toLowerCase().trim());
        if (document.getMother() != null) document.setMother(document.getMother().toLowerCase().trim());
        if (document.getSpouse() != null) document.setSpouse(document.getSpouse().toLowerCase().trim());
        if (document.getEmail() != null) document.setEmail(document.getEmail().toLowerCase().trim());
    }
}
