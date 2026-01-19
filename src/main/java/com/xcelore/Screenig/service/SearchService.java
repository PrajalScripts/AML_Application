package com.xcelore.Screenig.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xcelore.Screenig.dto.SearchResult;
import com.xcelore.Screenig.util.DataConversionUtil;
import com.xcelore.Screenig.util.ExcelExportUtil;
import com.xcelore.Screenig.util.MatchExplanationUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.time.Duration;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class SearchService {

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
    }

    public List<SearchResult> searchWithFieldScores(Map<String, String> queryParams, int topK) {
        Map<String, String> normalizedParams = DataConversionUtil.normalizeQueryParams(queryParams);
        List<SearchResult> topResults = searchTopK(normalizedParams, topK);
        return enrichWithFieldScores(topResults, normalizedParams);
    }

    private List<SearchResult> searchTopK(Map<String, String> queryParams, int topK) {
        boolean onlyImageSearch = queryParams.size() == 1 && queryParams.containsKey("imageUrl");
        
        if (onlyImageSearch) {
            return searchByImageOnly(queryParams.get("imageUrl"), topK);
        }
        
        float[] queryVector = combinedVectorService.generateQueryVector(queryParams);
        
        Map<String, Object> searchRequest = Map.of(
                "vector", Map.of("name", "combined", "vector", DataConversionUtil.floatArrayToList(queryVector)),
                "limit", topK,
                "with_payload", true
        );

        try {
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
            log.error("Search failed: {}", e.getMessage());
            throw new RuntimeException("Search operation failed", e);
        }
    }
    
    private List<SearchResult> searchByImageOnly(String imageUrl, int topK) {
        try {
            List<Double> faceEmbedding = faceEmbeddingService.generateFaceEmbedding(imageUrl);
            if (faceEmbedding == null) {
                return new ArrayList<>();
            }
            
            float[] faceVector = new float[faceEmbedding.size()];
            for (int i = 0; i < faceEmbedding.size(); i++) {
                faceVector[i] = faceEmbedding.get(i).floatValue();
            }
            
            Map<String, Object> searchRequest = Map.of(
                    "vector", Map.of("name", "imageUrl", "vector", DataConversionUtil.floatArrayToList(faceVector)),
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
            log.error("Image search failed: {}", e.getMessage());
            return new ArrayList<>();
        }
    }

    private List<SearchResult> enrichWithFieldScores(List<SearchResult> results, Map<String, String> queryParams) {
        Map<String, float[]> queryEmbeddings = generateQueryEmbeddings(queryParams);
        int queryFieldCount = queryEmbeddings.size();
        
        return results.stream()
                .map(result -> enrichSingleResult(result, queryEmbeddings, queryFieldCount))
                .sorted((r1, r2) -> Double.compare(r2.getOverallScore(), r1.getOverallScore()))
                .toList();
    }

    private SearchResult enrichSingleResult(SearchResult result, Map<String, float[]> queryEmbeddings, int queryFieldCount) {
        Map<String, Double> fieldScores = calculateFieldScores(result.getPepId(), queryEmbeddings);
        
        double overallScore = fieldScores.values().stream().mapToDouble(Double::doubleValue).sum() / queryFieldCount;
        String matchExplanation = MatchExplanationUtil.generateMatchExplanation(fieldScores);
        
        return SearchResult.builder()
                .pepId(result.getPepId())
                .name(result.getName())
                .shortName(result.getShortName())
                .father(result.getFather())
                .mother(result.getMother())
                .spouse(result.getSpouse())
                .overallScore(Math.min(overallScore, 1.0))
                .fieldScores(fieldScores)
                .matchExplanation(matchExplanation)
                .build();
    }

    private Map<String, Double> calculateFieldScores(String pepId, Map<String, float[]> queryEmbeddings) {
        Map<String, Double> scores = new HashMap<>();
        
        for (Map.Entry<String, float[]> entry : queryEmbeddings.entrySet()) {
            String field = entry.getKey();
            float[] queryVector = entry.getValue();
            
            double score = searchSingleField(pepId, field, queryVector);
            scores.put(field, score);
        }
        
        return scores;
    }

    private double searchSingleField(String pepId, String field, float[] queryVector) {
        Map<String, Object> searchRequest = Map.of(
                "vector", Map.of("name", field, "vector", DataConversionUtil.floatArrayToList(queryVector)),
                "filter", Map.of("must", List.of(Map.of("key", "pepId", "match", Map.of("value", pepId)))),
                "limit", 1
        );

        try {
            JsonNode response = webClient
                    .post()
                    .uri("/collections/{collection}/points/search", collectionName)
                    .bodyValue(searchRequest)
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .timeout(Duration.ofSeconds(10))
                    .block();

            JsonNode result = Objects.requireNonNull(response,"Response from API is null").path("result");
            if (result.isArray() && !result.isEmpty()) {
                double score = result.get(0).path("score").asDouble();
                return Math.min(score, 1.0);
            }
            return 0.0;
        } catch (Exception e) {
            log.warn("Failed to get {} score for pepId {}: {}", field, pepId, e.getMessage());
            return 0.0;
        }
    }

    private static final Set<String> TEXT_FIELDS = Set.of("name", "shortName", "father", "mother", "spouse");
    private static final String IMAGE_FIELD = "imageUrl";

    private Map<String, float[]> generateQueryEmbeddings(Map<String, String> queryParams) {
        Map<String, float[]> embeddings = new HashMap<>();
        
        generateTextEmbeddings(queryParams, embeddings);
        generateImageEmbedding(queryParams, embeddings);
        
        return embeddings;
    }
    
    private void generateTextEmbeddings(Map<String, String> queryParams, Map<String, float[]> embeddings) {
        TEXT_FIELDS.forEach(field -> {
            String value = queryParams.get(field);
            if (DataConversionUtil.isValidValue(value)) {
                embeddings.put(field, embeddingService.generateEmbedding(value));
            }
        });
    }
    
    private void generateImageEmbedding(Map<String, String> queryParams, Map<String, float[]> embeddings) {
        String imageUrl = queryParams.get(IMAGE_FIELD);
        if (!DataConversionUtil.isValidValue(imageUrl)) {
            return;
        }
        
        try {
            List<Double> faceEmbedding = faceEmbeddingService.generateFaceEmbedding(imageUrl);
            if (faceEmbedding != null) {
                float[] faceVector = new float[faceEmbedding.size()];
                for (int i = 0; i < faceEmbedding.size(); i++) {
                    faceVector[i] = faceEmbedding.get(i).floatValue();
                }
                embeddings.put(IMAGE_FIELD, faceVector);
            }
        } catch (Exception e) {
            log.warn("Failed to generate face embedding for {}: {}", imageUrl, e.getMessage());
        }
    }
    
    private List<SearchResult> parseSearchResults(JsonNode response) {
        List<SearchResult> results = new ArrayList<>();
        JsonNode resultArray = response.path("result");
        
        if (resultArray.isArray()) {
            for (JsonNode result : resultArray) {
                JsonNode payload = result.path("payload");
                SearchResult searchResult = SearchResult.builder()
                        .pepId(payload.path("pepId").asText())
                        .name(payload.path("name").asText())
                        .shortName(payload.path("shortName").asText())
                        .father(payload.path("father").asText())
                        .mother(payload.path("mother").asText())
                        .spouse(payload.path("spouse").asText())
                        .overallScore(result.path("score").asDouble())
                        .build();
                results.add(searchResult);
            }
        }
        
        return results;
    }
    
    public byte[] exportToExcel(List<SearchResult> results) throws IOException {
        return ExcelExportUtil.exportToExcel(results);
    }
}