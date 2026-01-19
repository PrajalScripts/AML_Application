package com.xcelore.Screenig.controller;

import com.xcelore.Screenig.dto.SearchResult;
import com.xcelore.Screenig.service.SearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
@Slf4j
public class SearchController {

    private final SearchService searchService;

    @PostMapping("/pep")
    public ResponseEntity<List<SearchResult>> searchPep(
            @RequestBody Map<String, String> queryParams,
            @RequestParam(defaultValue = "5") int topK) {
        
        try {
            List<SearchResult> results = searchService.searchWithFieldScores(queryParams, topK);
            return ResponseEntity.ok(results);
        } catch (Exception e) {
            log.error("Search failed: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @PostMapping("/pep/export")
    public ResponseEntity<byte[]> exportSearchResults(
            @RequestBody Map<String, String> queryParams,
            @RequestParam(defaultValue = "5") int topK) {
        
        try {
            List<SearchResult> results = searchService.searchWithFieldScores(queryParams, topK);
            byte[] excelData = searchService.exportToExcel(results);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", "search_results.xlsx");
            
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(excelData);
        } catch (Exception e) {
            log.error("Export failed: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
}