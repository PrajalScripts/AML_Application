package com.xcelore.Screenig.service;

import com.xcelore.Screenig.util.ExcelUtils;
import com.xcelore.Screenig.util.QdrantUtils;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ExcelToQdrantService {

    private final ExcelUtils excelUtils;
    private final QdrantUtils qdrantUtils;
    private final EmbeddingService embeddingService;
    private final CombinedVectorService combinedVectorService;
    private final FaceEmbeddingService faceEmbeddingService;

    @Value("${qdrant.collection.name:pep-collection-v2}")
    private String collectionName;

    @Value("${excel.batch.size:100}")
    private int batchSize;

    private static final Set<String> VALID_PEP_FIELDS = Set.of(
            "pepId", "name", "shortName", "designation", "party",
            "birthDate", "gender", "imageUrl", "father", "mother",
            "spouse", "relatives", "source"
    );

    private static final Set<String> TEXT_EMBEDDING_FIELDS = Set.of(
            "name", "shortName", "father", "mother", "spouse"
    );
    
    private static final String FACE_EMBEDDING_FIELD = "imageUrl";
    private static final String COMBINED_VECTOR_NAME = "combined";

    public void processExcelFile(InputStream inputStream) throws IOException {
        List<Map<String, String>> excelData = excelUtils.readExcelFile(inputStream);
        validateHeaders(excelData);
        processData(excelData);
    }



    private void validateHeaders(List<Map<String, String>> excelData) {
        if (excelData.isEmpty()) return;
        
        Set<String> headers = excelData.getFirst().keySet();
        Set<String> invalidHeaders = headers.stream()
                .filter(header -> !VALID_PEP_FIELDS.contains(header))
                .collect(Collectors.toSet());
        
        if (!invalidHeaders.isEmpty()) {
            throw new IllegalArgumentException("Invalid headers found: " + invalidHeaders + 
                    ". Valid headers are: " + VALID_PEP_FIELDS);
        }
        
        log.info("Header validation passed. Found {} valid headers", headers.size());
    }

    private void processData(List<Map<String, String>> excelData) {
        if (excelData.isEmpty()) {
            log.warn("No data found in Excel file");
            return;
        }

        List<Map<String, Object>> batch = new ArrayList<>();
        
        for (Map<String, String> row : excelData) {
            Map<String, String> validRow = filterValidFields(row);
            Map<String, float[]> namedVectors = generateNamedVectors(validRow);
            
            if (namedVectors.isEmpty()) {
                log.warn("Skipping row with no embedding fields: {}", validRow);
                continue;
            }

            Map<String, Object> point = qdrantUtils.createPoint(namedVectors, validRow);
            batch.add(point);

            if (batch.size() >= batchSize) {
                qdrantUtils.bulkInsert(collectionName, batch);
                batch.clear();
            }
        }

        if (!batch.isEmpty()) {
            qdrantUtils.bulkInsert(collectionName, batch);
        }

        log.info("Successfully processed {} rows from Excel file", excelData.size());
    }

    private Map<String, String> filterValidFields(Map<String, String> row) {
        return row.entrySet().stream()
                .filter(entry -> VALID_PEP_FIELDS.contains(entry.getKey()))
                .collect(Collectors.toMap(
                    Map.Entry::getKey, 
                    entry -> normalizeFieldValue(entry.getKey(), entry.getValue())
                ));
    }
    
    private String normalizeFieldValue(String fieldName, String value) {
        if (value == null) {
            return null;
        }
        return TEXT_EMBEDDING_FIELDS.contains(fieldName) ? value.toLowerCase().trim() : value;
    }

    private Map<String, float[]> generateNamedVectors(Map<String, String> row) {
        Map<String, float[]> vectors = new HashMap<>();
        
        generateTextEmbeddings(row, vectors);
        generateFaceEmbedding(row, vectors);
        generateCombinedVector(vectors);
        
        return vectors;
    }
    
    private void generateTextEmbeddings(Map<String, String> row, Map<String, float[]> vectors) {
        TEXT_EMBEDDING_FIELDS.forEach(field -> {
            String value = row.get(field);
            if (isValidValue(value)) {
                vectors.put(field, embeddingService.generateEmbedding(value));
            }
        });
    }
    
    private void generateFaceEmbedding(Map<String, String> row, Map<String, float[]> vectors) {
        String imageUrl = row.get(FACE_EMBEDDING_FIELD);
        if (!isValidValue(imageUrl)) {
            return;
        }
        
        try {
            List<Double> faceEmbedding = faceEmbeddingService.generateFaceEmbedding(imageUrl);
            if (faceEmbedding != null) {
                float[] faceVector = convertToFloatArray(faceEmbedding);
                vectors.put(FACE_EMBEDDING_FIELD, faceVector);
            }
        } catch (Exception e) {
            log.warn("Failed to generate face embedding for imageUrl: {}", imageUrl, e);
        }
    }
    
    private void generateCombinedVector(Map<String, float[]> vectors) {
        if (!vectors.isEmpty()) {
            float[] combinedVector = combinedVectorService.generateCombinedVectorFromEmbeddings(vectors);
            vectors.put(COMBINED_VECTOR_NAME, combinedVector);
        }
    }
    
    private boolean isValidValue(String value) {
        return value != null && !value.isBlank();
    }
    
    private float[] convertToFloatArray(List<Double> doubleList) {
        float[] result = new float[doubleList.size()];
        for (int i = 0; i < doubleList.size(); i++) {
            result[i] = doubleList.get(i).floatValue();
        }
        return result;
    }
}