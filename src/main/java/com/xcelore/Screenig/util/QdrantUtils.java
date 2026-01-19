package com.xcelore.Screenig.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;

@Component
@RequiredArgsConstructor
@Slf4j
public class QdrantUtils {

    private final WebClient.Builder webClientBuilder;
    private final ObjectMapper objectMapper;

    @Value("${qdrant.url:http://localhost:6333}")
    private String qdrantUrl;

    public void bulkInsert(String collectionName, List<Map<String, Object>> points) {
        WebClient client = webClientBuilder.baseUrl(qdrantUrl).build();
        
        Map<String, Object> request = Map.of("points", points);
        
        client.put()
                .uri("/collections/{collection}/points", collectionName)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(String.class)
                .doOnSuccess(response -> log.info("Successfully inserted {} points to collection: {}", points.size(), collectionName))
                .doOnError(error -> log.error("Failed to insert points: {}", error.getMessage()))
                .block();
    }

    public Map<String, Object> createPoint(Map<String, float[]> namedVectors, Map<String, String> payload) {
        Map<String, Object> point = new HashMap<>();
        
        String pepId = payload.get("pepId");
        String pointId = pepId != null ? generateUuidFromPepId(pepId) : UUID.randomUUID().toString();
        point.put("id", pointId);
        
        Map<String, List<Float>> vectors = new HashMap<>();
        for (Map.Entry<String, float[]> entry : namedVectors.entrySet()) {
            List<Float> vectorList = new ArrayList<>();
            for (float f : entry.getValue()) {
                vectorList.add(f);
            }
            vectors.put(entry.getKey(), vectorList);
        }
        
        point.put("vector", vectors);
        point.put("payload", normalizePayload(payload));
        return point;
    }

    private Map<String, String> normalizePayload(Map<String, String> payload) {
        Map<String, String> normalized = new HashMap<>(payload);
        String[] nameFields = {"name", "shortName", "father", "mother", "spouse"};
        
        for (String field : nameFields) {
            String value = normalized.get(field);
            if (value != null && !value.isBlank()) {
                String normalizedValue = value.toLowerCase().trim();
                normalized.put(field, normalizedValue);
                log.debug("Normalized field '{}': '{}' -> '{}'", field, value, normalizedValue);
            }
        }
        
        return normalized;
    }

    private String generateUuidFromPepId(String pepId) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(pepId.getBytes(StandardCharsets.UTF_8));
            
            long mostSigBits = 0;
            long leastSigBits = 0;
            
            for (int i = 0; i < 8; i++) {
                mostSigBits = (mostSigBits << 8) | (hash[i] & 0xff);
            }
            for (int i = 8; i < 16; i++) {
                leastSigBits = (leastSigBits << 8) | (hash[i] & 0xff);
            }
            
            return new UUID(mostSigBits, leastSigBits).toString();
        } catch (Exception e) {
            log.error("Failed to generate UUID from pepId: {}", pepId, e);
            return UUID.randomUUID().toString();
        }
    }
}