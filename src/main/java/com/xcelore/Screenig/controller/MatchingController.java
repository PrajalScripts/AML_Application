package com.xcelore.Screenig.controller;

import com.xcelore.Screenig.document.PepDocument;
import com.xcelore.Screenig.dto.PepMatchRequest;
import com.xcelore.Screenig.service.MatchingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/pep")
@RequiredArgsConstructor
public class MatchingController {

    private final MatchingService pepMatchingService;

    @PostMapping("/match")
    public ResponseEntity<List<Map<String, Object>>> findMatches(@RequestBody PepMatchRequest request) {
        // Normalize name fields in the request
        normalizeNameFields(request.getPep());
        List<Map<String, Object>> matches = pepMatchingService.findTopMatches(request.getPep(), request.getK());
        return ResponseEntity.ok(matches);
    }

    private void normalizeNameFields(PepDocument pep) {
        if (pep.getName() != null) pep.setName(pep.getName().toLowerCase().trim());
        if (pep.getShortName() != null) pep.setShortName(pep.getShortName().toLowerCase().trim());
        if (pep.getFather() != null) pep.setFather(pep.getFather().toLowerCase().trim());
        if (pep.getMother() != null) pep.setMother(pep.getMother().toLowerCase().trim());
        if (pep.getSpouse() != null) pep.setSpouse(pep.getSpouse().toLowerCase().trim());
    }
}