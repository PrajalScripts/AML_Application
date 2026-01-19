package com.xcelore.Screenig.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xcelore.Screenig.document.PepDocument;
import com.xcelore.Screenig.repository.PepDocumentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class PepService {
    
    private final PepDocumentRepository pepDocumentRepository;
    private final ObjectMapper objectMapper;
    
    public void processJsonFile(MultipartFile file) throws Exception {
        List<PepDocument> entities = new ArrayList<>();
        
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    JsonNode jsonNode = objectMapper.readTree(line);
                    PepDocument entity = mapJsonToPepDocument(jsonNode);
                    entities.add(entity);
                }
            }
        }
        
        pepDocumentRepository.saveAll(entities);
        log.info("Processed {} PEP records", entities.size());
    }
    
    private PepDocument mapJsonToPepDocument(JsonNode jsonNode) {
        PepDocument entity = new PepDocument();
        
        // Root level fields
        entity.setPepId(jsonNode.path("id").asText());
        entity.setRootId(jsonNode.path("id").asText());
        entity.setRootCaption(jsonNode.path("caption").asText());
        entity.setRootSchema(jsonNode.path("schema").asText());
        entity.setRootReferents(getStringList(jsonNode.path("referents")));
        entity.setRootDatasets(getStringList(jsonNode.path("datasets")));
        entity.setRootFirstSeen(parseDateTime(jsonNode.path("first_seen").asText()));
        entity.setRootLastSeen(parseDateTime(jsonNode.path("last_seen").asText()));
        entity.setRootLastChange(parseDateTime(jsonNode.path("last_change").asText()));
        entity.setRootTarget(jsonNode.path("target").asBoolean());
        
        // Properties mapping
        JsonNode properties = jsonNode.path("properties");
        entity.setName(getFirstValue(properties.path("name")));
        entity.setEmail(getFirstValue(properties.path("email")));
        entity.setParty(getStringList(properties.path("political")));
        entity.setSourceUrl(getFirstValue(properties.path("sourceUrl")));
        
        String birthDateStr = getFirstValue(properties.path("birthDate"));
        if (birthDateStr != null) {
            entity.setBirthDate(String.valueOf(LocalDate.parse(birthDateStr)));
        }
        
        return entity;
    }
    
    private List<String> getStringList(JsonNode node) {
        List<String> list = new ArrayList<>();
        if (node.isArray()) {
            node.forEach(item -> list.add(item.asText()));
        }
        return list.isEmpty() ? null : list;
    }
    
    private String getFirstValue(JsonNode node) {
        if (node.isArray() && !node.isEmpty()) {
            return node.get(0).asText();
        }
        return node.isTextual() ? node.asText() : null;
    }
    
    private LocalDateTime parseDateTime(String dateTimeStr) {
        if (dateTimeStr == null || dateTimeStr.isEmpty()) return null;
        return LocalDateTime.parse(dateTimeStr, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
    }
}
