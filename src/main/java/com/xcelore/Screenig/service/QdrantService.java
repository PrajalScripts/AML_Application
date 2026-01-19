package com.xcelore.Screenig.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.xcelore.Screenig.document.PepDocument;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import jakarta.annotation.PostConstruct;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class QdrantService {

    private final EmbeddingService embeddingService;
    private final CombinedVectorService combinedVectorService;
    private final FaceEmbeddingService faceEmbeddingService;
    private final WebClient.Builder webClientBuilder;
    private final ObjectMapper objectMapper;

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
        ensureCollectionExists();
    }
    
    private void ensureCollectionExists() {
        try {
            // Check if collection exists
            webClient.get()
                    .uri("/collections/{collection}", collectionName)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
            log.info("Collection '{}' exists", collectionName);
        } catch (Exception e) {
            log.warn("Collection '{}' does not exist or is not accessible: {}", collectionName, e.getMessage());
            log.info("Please run QdrantSchemaSetup to create the collection");
        }
    }

    public void insertPep(PepDocument pep) {
        try {
            log.debug("Pep doc is : {}", pep.toString());
            log.info("Inserting PEP document: {}", pep.getPepId());

            // Generate embeddings once and reuse
            Map<String, float[]> fieldEmbeddings = generateFieldEmbeddings(pep);
            log.info("Generated Embedding are :"+fieldEmbeddings.toString());
            // Generate combined vector from existing embeddings (no duplicate calls)
            float[] combinedVector = combinedVectorService.generateCombinedVectorFromEmbeddings(fieldEmbeddings);
            log.info("Generated combined vector with dimension: {}", combinedVector.length);

            //building Qdrant Point
            Map<String, Object> point = buildQdrantPoint(pep, fieldEmbeddings, combinedVector);

            // Insert into Qdrant
            insertPoint(point);

            log.info("Successfully inserted PEP document with ID: {}", point.get("id"));

        } catch (Exception e) {
            log.error("Failed to insert PEP document with ID: {}", pep.getPepId());
            throw new RuntimeException("Failed to insert PEP document", e);
        }
    }

    private Map<String, float[]> generateFieldEmbeddings(@NotNull PepDocument pep) {
        Map<String, float[]> embeddings = new HashMap<>();

        log.debug("Generating embeddings for PEP: {}", pep.getPepId());
        embeddings.put("name", embeddingService.generateEmbedding(pep.getName()));
        embeddings.put("shortName", embeddingService.generateEmbedding(pep.getShortName()));
        embeddings.put("father", embeddingService.generateEmbedding(pep.getFather()));
        embeddings.put("mother", embeddingService.generateEmbedding(pep.getMother()));
        embeddings.put("spouse", embeddingService.generateEmbedding(pep.getSpouse()));
        
//generating face embedding if present
        if (pep.getImageUrl() != null && !pep.getImageUrl().trim().isEmpty()) {
            try {
                List<Double> faceEmbedding = faceEmbeddingService.generateFaceEmbedding(pep.getImageUrl());
                if (faceEmbedding != null) {
                    Float[] faceEmbeddingArray = faceEmbedding.stream()
                        .map(Double::floatValue)
                        .toList()
                        .toArray(new Float[0]);
                    float[] primitiveArray = new float[faceEmbeddingArray.length];
                    for (int i = 0; i < faceEmbeddingArray.length; i++) {
                        primitiveArray[i] = faceEmbeddingArray[i];
                    }
                    embeddings.put("imageUrl", primitiveArray);
                    log.info("Generated face embedding with dimension: {}", faceEmbedding.size());
                }
            } catch (Exception e) {
                log.warn("Failed to generate face embedding for image URL: {}", pep.getImageUrl(), e);
            }
        }

        // Verify all embeddings have same dimension
        embeddings.forEach((field, embedding) ->
            log.debug("Field '{}' embedding dimension: {}", field, embedding.length));

        return embeddings;
    }

    private Map<String, Object> buildQdrantPoint(PepDocument pep, Map<String, float[]> fieldEmbeddings, float[] combinedVector) {
        String pepId = pep.getPepId();
        String pointId = generateUuidFromPepId(pepId);
        log.info("Generated UUID from pepId {}: {}", pepId, pointId);

        Map<String, Object> point = new HashMap<>();
        point.put("id", pointId);
        
        // Convert float arrays to Lists for JSON serialization
        Map<String, List<Float>> vectorMap = preparingPoint(fieldEmbeddings, combinedVector);

        log.info("Vector dimensions: {}", vectorMap.entrySet().stream()
            .collect(java.util.stream.Collectors.toMap(
                Map.Entry::getKey, 
                entry -> entry.getValue().size()
            )));
        
        point.put("vector", vectorMap);

        // Store all document data in payload
//        Map<String, Object> payload = new HashMap<>();
//        payload.put("pepId", pepId);
//        payload.put("name", normalizeValue(pep.getName()));
//        payload.put("shortName", normalizeValue(pep.getShortName()));
//        payload.put("father", normalizeValue(pep.getFather()));
//        payload.put("mother", normalizeValue(pep.getMother()));
//        payload.put("spouse", normalizeValue(pep.getSpouse()));
//        payload.put("designation", pep.getDesignation());
//        payload.put("party", pep.getParty());
//        payload.put("birthDate", pep.getBirthDate());
//        payload.put("gender", normalizeValue(pep.getGender()));
//        payload.put("imageUrl", pep.getImageUrl());
//        payload.put("relatives", pep.getRelatives());
//        payload.put("source", normalizeValue(pep.getSource()));


        point.put("payload", pep);

        log.debug("Built Qdrant point with ID: {} (from pepId: {}) and vector dimension: {}",
                 pointId, pepId, combinedVector.length);
        return point;
    }

    private static @NotNull Map<String, List<Float>> preparingPoint(Map<String, float[]> fieldEmbeddings, float[] combinedVector) {
        Map<String, List<Float>> vectorMap = new HashMap<>();
        for (Map.Entry<String, float[]> entry : fieldEmbeddings.entrySet()) {
            List<Float> vectorList = new ArrayList<>();
            for (float f : entry.getValue()) {
                vectorList.add(f);
            }
            vectorMap.put(entry.getKey(), vectorList);
        }

        // Add combined vector
        List<Float> combinedList = new ArrayList<>();
        for (float f : combinedVector) {
            combinedList.add(f);
        }
        vectorMap.put("combined", combinedList);
        return vectorMap;
    }

    private String generateUuidFromPepId(String pepId){
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(pepId.getBytes(StandardCharsets.UTF_8));
            
            // Use first 16 bytes of hash to create UUID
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

    private void insertPoint(Map<String, Object> point) {
        Map<String, Object> requestBody = Map.of("points", List.of(point));


        try {
            String response = webClient
                    .put()
                    .uri("/collections/{collection}/points", collectionName)
                    .header("Content-Type", "application/json")
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(30))
                    .block();

            log.info("Qdrant response: {}", response);
        } catch (Exception e) {
            log.error("Failed to insert point into Qdrant: {}", e.getMessage());
            throw new RuntimeException("Qdrant insertion failed", e);
        }
    }

    private String normalizeValue(String value) {
        return value != null ? value.toLowerCase().trim() : null;
    }
}