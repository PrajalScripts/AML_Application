package com.xcelore.Screenig.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class FaceEmbeddingService {

    private final RestTemplate restTemplate;

    @Value("${face.embedding.service.url:http://localhost:5001}")
    private String faceEmbeddingServiceUrl;

    public List<Double> generateFaceEmbedding(String imageUrl) {
        try {
            String url = faceEmbeddingServiceUrl + "/face-embedding";
            log.debug("Calling face embedding service at: {} for image: {}", url, imageUrl);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            Map<String, String> request = new HashMap<>();
            request.put("image_url", imageUrl);
            
            HttpEntity<Map<String, String>> entity = new HttpEntity<>(request, headers);
            
            ResponseEntity<Map> response = restTemplate.postForEntity(url, entity, Map.class);
            
            log.info("Face embedding service response status: {}", response.getStatusCode());
            
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> responseBody = response.getBody();
                log.info("Response body keys: {}", responseBody.keySet());
                
                if (responseBody.containsKey("embedding")) {
                    List<Double> embedding = (List<Double>) responseBody.get("embedding");
                    log.info("Successfully generated face embedding with dimension: {}", embedding.size());
                    return embedding;
                } else if (responseBody.containsKey("detail")) {
                    log.error("Face embedding service error: {}", responseBody.get("detail"));
                }
            }
            
            log.warn("Failed to generate face embedding for image: {} - Response: {}", imageUrl, response.getBody());
            return null;
            
        } catch (Exception e) {
            log.error("Error generating face embedding for image {}: {}", imageUrl, e.getMessage(), e);
            return null;
        }
    }
}