//package com.xcelore.Screenig.service.impl;
//
//import com.fasterxml.jackson.core.JsonProcessingException;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import com.xcelore.Screenig.document.PepDocument;
//import com.xcelore.Screenig.response.GenericResponse;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.elasticsearch.client.Request;
//import org.elasticsearch.client.RequestOptions;
//import org.elasticsearch.client.Response;
//import org.elasticsearch.client.RestClient;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.HttpStatusCode;
//import org.springframework.stereotype.Service;
//
//import java.io.IOException;
//import java.util.List;
//
///**
// * Service for managing documents in the "pep-settings" index.
// * Supports bulk add/update and bulk delete operations.
// */
//@Slf4j
//@Service
//@RequiredArgsConstructor
//public class PepServiceImpl {
//
//    private final RestClient restClient;
//    private final ObjectMapper objectMapper;
//
//    private static final String INDEX_NAME = "pep-settings";
//
//    /**
//     * Bulk save or update documents.
//     */
//    public GenericResponse<Void> bulkSave(List<PepDocument> documents) {
//        if (documents == null || documents.isEmpty()) {
//            log.warn("No documents provided for bulk save.");
//            return GenericResponse.<Void>builder()
//                    .message("No documents to save.")
//                    .success(false)
//                    .build();
//        }
//        StringBuilder bulkRequestBody = new StringBuilder();
//
//        for (PepDocument document : documents) {
//            if (document.getPepId() == null || document.getPepId().isBlank()) {
//                log.warn("Skipping document with missing ID");
//                continue;
//            }
//            try {
//                // Normalize name fields to lowercase
//                normalizeNameFields(document);
//
//                // bulk metadata line
//                String metadata = String.format(
//                        "{\"index\":{\"_index\":\"%s\",\"_id\":\"%s\"}}%n",
//                        INDEX_NAME, document.getPepId()
//                );
//                // document JSON
//                String data = objectMapper.writeValueAsString(document) + "\n";
//
//                bulkRequestBody.append(metadata).append(data);
//            } catch (JsonProcessingException e) {
//                log.error("Failed to serialize document with id={}", document.getPepId(), e);
//            }
//        }
//
//        executeBulk(bulkRequestBody.toString(), "save/update");
//
//        return GenericResponse.<Void>builder()
//                .message("Bulk save/update completed.")
//                .success(true)
//                .build();
//    }
//
//    /**
//     * Bulk delete documents by IDs.
//     */
//    public GenericResponse<String> bulkDelete(List<String> ids) {
////        List<String> ids = documents.stream()
////                .map(PepDocument::getPepId)
////                .toList();
//        if (ids == null || ids.isEmpty()) {
//            log.warn("No IDs provided for bulk delete.");
//            return null;
//        }
//
//        StringBuilder bulkRequestBody = new StringBuilder();
//
//        for (String id : ids) {
//            if (id == null || id.isBlank()) {
//                log.warn("Skipping null/blank id in bulk delete");
//                continue;
//            }
//            String metadata = String.format(
//                    "{\"delete\":{\"_index\":\"%s\",\"_id\":\"%s\"}}%n",
//                    INDEX_NAME, id
//            );
//            bulkRequestBody.append(metadata);
//        }
//
//        executeBulk(bulkRequestBody.toString(), "delete");
//        return GenericResponse.<String>builder()
//                .message("successfully deleted "+ids.size()+" records")
//                .success(true)
//                .data("Deleted IDs: " + ids)
//                .statusCode(HttpStatus.OK.value())
//                .build();
//    }
//
//    /**
//     * Normalizes name fields to lowercase
//     */
//    private void normalizeNameFields(PepDocument document) {
//        if (document.getName() != null) {
//            document.setName(document.getName().toLowerCase().trim());
//        }
//        if (document.getShortName() != null) {
//            document.setShortName(document.getShortName().toLowerCase().trim());
//        }
//        if (document.getFather() != null) {
//            document.setFather(document.getFather().toLowerCase().trim());
//        }
//        if (document.getMother() != null) {
//            document.setMother(document.getMother().toLowerCase().trim());
//        }
//        if (document.getSpouse() != null) {
//            document.setSpouse(document.getSpouse().toLowerCase().trim());
//        }
//    }
//
//    /**
//     * Executes a bulk request against Elasticsearch.
//     */
//    private void executeBulk(String requestBody, String operation) {
//        if (requestBody == null || requestBody.isBlank()) {
//            log.warn("Empty bulk request body, skipping {}", operation);
//            return;
//        }
//
//        Request request = new Request("POST", "/_bulk");
//        request.setJsonEntity(requestBody);
//        request.setOptions(RequestOptions.DEFAULT);
//        request.addParameter("refresh", "true"); // force refresh after operation
//
//        try {
//            Response response = restClient.performRequest(request);
//            log.info("Bulk {} completed. Status: {}", operation, response.getStatusLine().getStatusCode());
//        } catch (IOException e) {
//            log.error("Bulk {} failed", operation, e);
//            throw new RuntimeException("Bulk " + operation + " failed: " + e.getMessage(), e);
//        }
//    }
//}
