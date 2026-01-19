package com.xcelore.Screenig.service;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;


@Service
@RequiredArgsConstructor
@Slf4j
public class EmbeddingService {
    private final WebClient.Builder webClientBuilder;
    
    @Value("${embedding.service.url:http://localhost:8000}")
    private String embeddingServiceUrl;
    
    private WebClient webClient;

    @PostConstruct
    public void init() {
        this.webClient = webClientBuilder
                .baseUrl(embeddingServiceUrl)
                .build();
    }

    public float[] generateEmbedding(String text) {
        if (text == null || text.isBlank()) {
            return createZeroVector();
        }

        Map<String, String> body = Map.of("text", text);

        try {
            return webClient
                    .post()
                    .uri("/embed")
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .timeout(Duration.ofSeconds(30))
                    .map(this::extractEmbedding)
                    .onErrorReturn(createZeroVector())
                    .block();
        } catch (WebClientException e) {
            log.error("Failed to generate embedding for text: {}", e.getMessage());
            return createZeroVector();
        }
    }
    
    private float[] createZeroVector() {
        return new float[384]; // all-MiniLM-L6-v2 dimension
    }
    

    
    private float[] extractEmbedding(JsonNode json) {
        JsonNode embeddingNode = json.get("embedding");
        if (embeddingNode == null || !embeddingNode.isArray()) {
            log.warn("Invalid response structure: missing or invalid embedding field");
            return createZeroVector();
        }
        
        List<Float> arr = new ArrayList<>();
        for (JsonNode n : embeddingNode) {
            arr.add((float) n.asDouble());
        }
        
        float[] result = new float[arr.size()];
        for (int i = 0; i < arr.size(); i++) {
            result[i] = arr.get(i);
        }
        log.info("Received embedding: {}", result.length);
        return result;
    }
}