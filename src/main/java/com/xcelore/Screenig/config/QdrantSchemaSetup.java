package com.xcelore.Screenig.config;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class QdrantSchemaSetup {

    private static final String QDRANT_URL = "http://localhost:6333/collections/pep-collection-v2";

    public static void main(String[] args) throws Exception {
        HttpClient client = HttpClient.newHttpClient();

        // Define schema JSON
        String schemaJson = """
                {
                   "vectors": {
                     "name": { "size": 384, "distance": "Cosine" },
                     "shortName": { "size": 384, "distance": "Cosine" },
                     "father": { "size": 384, "distance": "Cosine" },
                     "mother": { "size": 384, "distance": "Cosine" },
                     "spouse": { "size": 384, "distance": "Cosine" },
                     "imageUrl": { "size": 128, "distance": "Cosine" },
                     "combined": { "size": 384, "distance": "Cosine" }
                   },
                   "optimizers_config": {
                     "default_segment_number": 2
                   },
                   "params": {
                     "on_disk_payload": true
                   },
                   "hnsw_config": {
                     "m": 16,
                     "ef_construct": 200
                   },
                   "vectors_config": "multi",
                   "payload_schema": {
                     "pepId": { "type": "keyword" },
                     "name": { "type": "text" },
                     "shortName": { "type": "text" },
                     "designation": { "type": "keyword" },
                     "party": { "type": "keyword" },
                     "birthDate": { "type": "keyword" },
                     "gender": { "type": "keyword" },
                     "imageUrl": { "type": "keyword" },
                     "father": { "type": "text" },
                     "mother": { "type": "text" },
                     "spouse": { "type": "text" },
                     "relatives": { "type": "keyword" },
                     "source": { "type": "keyword" },
                     "email": { "type": "keyword" }
                   }
                 }
        """;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(new URI(QDRANT_URL))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(schemaJson))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        System.out.println("Status: " + response.statusCode());
        System.out.println("Response: " + response.body());
    }
}
