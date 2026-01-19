//package com.xcelore.Screenig.config;
//
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.web.client.RestTemplate;
//
//import java.util.Map;
//
//@Configuration
//public class WeaviateClient {
//
//        private final RestTemplate restTemplate;
//        private final String baseUrl;
//
//        public WeaviateClient(RestTemplate restTemplate,
//                              @Value("${weaviate.base-url}") String baseUrl) {
//            this.restTemplate = restTemplate;
//            this.baseUrl = baseUrl;
//        }
//
//        public String addObject(String className, Map<String, Object> properties) {
//            Map<String, Object> body = Map.of(
//                    "class", className,
//                    "properties", properties
//            );
//            return restTemplate.postForObject(baseUrl + "/v1/objects", body, String.class);
//        }
//
//        public void updateObject(String objectId, Map<String, Object> properties) {
//            Map<String, Object> body = Map.of("properties", properties);
//            restTemplate.put(baseUrl + "/v1/objects/" + objectId, body);
//        }
//
//        public void deleteObject(String objectId) {
//            restTemplate.delete(baseUrl + "/v1/objects/" + objectId);
//        }
//    }
//
