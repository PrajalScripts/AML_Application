package com.xcelore.Screenig.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xcelore.Screenig.document.PepDocument;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import jakarta.annotation.PostConstruct;
import java.time.Duration;
import java.util.*;
import java.util.Arrays;

@Service
@RequiredArgsConstructor
@Slf4j
public class MatchingService {

    private final EmbeddingService embeddingService;
    private final CombinedVectorService combinedVectorService;
    private final WebClient.Builder webClientBuilder;

    @Value("${qdrant.url:http://localhost:6333}")
    private String qdrantUrl;

    @Value("${qdrant.collection:pep-collection-v2}")
    private String collectionName;

    private WebClient webClient;

    @PostConstruct
    public void init() {
        this.webClient = webClientBuilder
                .baseUrl(qdrantUrl)
                .build();
    }

    public List<Map<String, Object>> findTopMatches(PepDocument pep, int topK) {
        try {
            log.info("Finding top {} matches for PEP: {}", topK, pep.getName());
            
            checkCollectionInfo();

            // Use the method that generates embeddings once internally
            float[] combinedVector = combinedVectorService.generateCombinedVector(pep);
            
            List<Float> vectorList = new ArrayList<>();
            for (float f : combinedVector) {
                vectorList.add(f);
            }
            
            Map<String, Object> searchRequest = Map.of(
                "vector", Map.of(
                    "name", "combined",
                    "vector", vectorList
                ),
                "limit", topK,
                "with_payload", true
            );
            
            JsonNode response = webClient
                    .post()
                    .uri("/collections/{collection}/points/search", collectionName)
                    .bodyValue(searchRequest)
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .timeout(Duration.ofSeconds(30))
                    .block();
                    
            return parseSearchResults(Objects.requireNonNull(response));

        } catch (Exception e) {
            log.error("Failed to find matches for PEP: {}", pep.getName(), e);
            throw new RuntimeException("PEP matching failed", e);
        }
    }

    private List<Map<String, Object>> parseSearchResults(JsonNode response) {
        List<Map<String, Object>> results = new ArrayList<>();
        
        JsonNode resultArray = response.get("result");
        if (resultArray != null && resultArray.isArray()) {
            log.info("Result array size: {}", resultArray.size());
            for (JsonNode result : resultArray) {
                double score = result.get("score").asDouble();
                log.info("Match found with score: {}", score);
                Map<String, Object> match = new HashMap<>();
                match.put("score", score);
                match.put("payload", result.get("payload"));
                results.add(match);
            }
        } else {
            log.warn("No result array found in response");
        }
        
        log.info("Found {} matches with payload", results.size());
        return results;
    }
    
    private void checkCollectionInfo() {
        try {
            JsonNode collectionInfo = webClient
                    .get()
                    .uri("/collections/{collection}", collectionName)
                    .retrieve()

                    .bodyToMono(JsonNode.class)
                    .block();
            
            JsonNode result = collectionInfo.get("result");
            if (result != null) {
                JsonNode pointsCount = result.get("points_count");
                if (pointsCount != null && pointsCount.asLong() == 0) {
                    throw new RuntimeException("Collection is empty. Please insert some PEP documents first.");
                }
                log.info("Collection has {} points", pointsCount.asLong());
            }
        } catch (Exception e) {
            log.error("Failed to get collection info: {}", e.getMessage());
            throw e;
        }
    }
}