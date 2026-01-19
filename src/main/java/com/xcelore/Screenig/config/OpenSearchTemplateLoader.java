//package com.xcelore.Screenig.config;
//
//import jakarta.annotation.PostConstruct;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.elasticsearch.client.Request;
//import org.elasticsearch.client.Response;
//import org.elasticsearch.client.RestClient;
//import org.springframework.core.io.ClassPathResource;
//import org.springframework.stereotype.Component;
//
//import java.io.File;
//import java.io.IOException;
//import java.nio.file.Files;
//
//@Component
//@RequiredArgsConstructor
//@Slf4j
//public class OpenSearchTemplateLoader {
//
//    private final RestClient restClient;
//
//    @PostConstruct
//    public void loadTemplates() {
//        log.info("====> Loading OpenSearch templates <===");
//        try {
//            ClassPathResource resourceDir = new ClassPathResource("openSearch/");
//            File folder = resourceDir.getFile();
//
//            File[] files = folder.listFiles((dir, name) -> name.endsWith(".json"));
//            if (files == null || files.length == 0) {
//                log.warn("==> No OpenSearch template found <==");
//                return;
//            }
//
//            for (File file : files) {
//                String indexName = file.getName().replace(".json", "");
//                String templateBody = Files.readString(file.toPath());
//
//                createIndexIfNotExists(indexName, templateBody);
//            }
//        } catch (IOException e) {
//            throw new RuntimeException("Error loading OpenSearch templates", e);
//        }
//    }
//
//    private void createIndexIfNotExists(String indexName, String templateBody) throws IOException {
//        // Check if index already exists
//        Request headRequest = new Request("HEAD", "/" + indexName);
//        Response headResponse = restClient.performRequest(headRequest);
//
//        if (headResponse.getStatusLine().getStatusCode() == 200) {
//            log.info("===> Index '{}' already exists. Skipping creation <===", indexName);
//            return;
//        }
//
//        // Create index
//        Request putRequest = new Request("PUT", "/" + indexName);
//        putRequest.setJsonEntity(templateBody);
//
//        Response response = restClient.performRequest(putRequest);
//        int statusCode = response.getStatusLine().getStatusCode();
//
//        if (statusCode >= 200 && statusCode < 300) {
//            log.info("===> Index '{}' created successfully <===", indexName);
//        } else {
//            log.error("===> Failed to create index '{}'. Status Code: {} <===", indexName, statusCode);
//        }
//    }
//}
