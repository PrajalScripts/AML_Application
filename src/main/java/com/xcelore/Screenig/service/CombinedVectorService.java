package com.xcelore.Screenig.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
public class CombinedVectorService {

    private static final Map<String, Double> FIELD_WEIGHTS = Map.of(
            "name", 0.5,
            "shortName", 0.2,
            "father", 0.15,
            "mother", 0.15
    );
    
    private static final String[] FIELD_ORDER = {"name", "shortName", "father", "mother"};

    private final EmbeddingService embeddingService;

    public CombinedVectorService(EmbeddingService embeddingService) {
        this.embeddingService = embeddingService;
    }

    /**
     * Generate combined vector for PepDocument fields
     * @param name Person's name
     * @param shortName Person's short name
     * @param father Father's name
     * @param mother Mother's name
     * @return Combined normalized vector
     */
    public float[] generateCombinedVector(String name, String shortName, String father, String mother) {
        Map<String, float[]> fieldEmbeddings = Map.of(
                "name", encodeField(name, "name"),
                "shortName", encodeField(shortName, "shortName"),
                "father", encodeField(father, "father"),
                "mother", encodeField(mother, "mother")
        );
        return combineVectors(fieldEmbeddings);
    }



    private float[] encodeField(String fieldValue, String fieldName) {
        if (fieldValue == null || fieldValue.isBlank()) {
            return createZeroVector(getEmbeddingDimension());
        }

        try {
            // Normalize to lowercase for name fields
            String normalizedValue = fieldValue.toLowerCase().trim();
            return embeddingService.generateEmbedding(normalizedValue);
        } catch (Exception e) {
            log.warn("Failed to encode field '{}', using zero vector: {}", fieldName, e.getMessage());
            return createZeroVector(getEmbeddingDimension());
        }
    }



    // normalize via n/||n||
    private float[] normalizeVector(float[] vector) {
        if (vector == null || vector.length == 0) {
            return vector;
        }

        // Calculate L2 norm (magnitude)
        double norm = 0.0;
        for (float value : vector) {
            norm += value * value;
        }
        norm = Math.sqrt(norm);

        // Avoid division by zero
        if (norm == 0.0) {
            return vector.clone();
        }

        // Normalize each element
        float[] normalizedVector = new float[vector.length];
        for (int i = 0; i < vector.length; i++) {
            normalizedVector[i] = (float) (vector[i] / norm);
        }

        return normalizedVector;
    }



    /**
     * Create zero vector of specified dimension
     */
    private float[] createZeroVector(int dimension) {
        return new float[dimension];
    }

    /**
     * Get embedding dimension from your embedding service
     * This should be implemented based on your actual embedding model
     */
    private int getEmbeddingDimension() {
        return 384; // all-MiniLM-L6-v2 dimension
    }

    /**
     * Generate combined vector from PepDocument
     */
    public float[] generateCombinedVector(com.xcelore.Screenig.document.PepDocument pepDocument) {
        return generateCombinedVector(
                pepDocument.getName(),
                pepDocument.getShortName(),
                pepDocument.getFather(),
                pepDocument.getMother()
        );
    }

    /**
     * Generate combined vector from pre-generated embeddings (optimized)
     */
    public float[] generateCombinedVectorFromEmbeddings(Map<String, float[]> fieldEmbeddings) {
        return combineVectors(fieldEmbeddings);
    }
    
    private float[] combineVectors(Map<String, float[]> fieldEmbeddings) {
        try {
            int dimension = getEmbeddingDimension();
            float[] combinedVector = new float[dimension];
            
            for (String field : FIELD_ORDER) {
                float[] vector = fieldEmbeddings.getOrDefault(field, createZeroVector(dimension));
                float[] normalizedVector = normalizeVector(vector);
                double weight = FIELD_WEIGHTS.get(field);
                
                for (int i = 0; i < dimension; i++) {
                    combinedVector[i] += normalizedVector[i] * weight;
                }
            }
            
            return normalizeVector(combinedVector);
        } catch (Exception e) {
            log.error("Error generating combined vector", e);
            throw new RuntimeException("Failed to generate combined vector", e);
        }
    }

    /**
     * Generate combined vector from query parameters
     */
    public float[] generateQueryVector(Map<String, String> queryParams) {
        String name = normalizeValue(queryParams.getOrDefault("name", ""));
        String shortName = normalizeValue(queryParams.getOrDefault("shortName", ""));
        String father = normalizeValue(queryParams.getOrDefault("father", ""));
        String mother = normalizeValue(queryParams.getOrDefault("mother", ""));

        return generateCombinedVector(name, shortName, father, mother);
    }

    private String normalizeValue(String value) {
        return value != null ? value.toLowerCase().trim() : "";
    }



    /**
     * Get current field weights
     */
    public Map<String, Double> getFieldWeights() {
        return new HashMap<>(FIELD_WEIGHTS);
    }
}