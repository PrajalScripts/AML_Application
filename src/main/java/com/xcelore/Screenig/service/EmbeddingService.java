package com.xcelore.Screenig.service;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;


@Service
@RequiredArgsConstructor
public class EmbeddingService {
    private final WebClient.Builder webClientBuilder;

    private WebClient client() {
        return webClientBuilder
                .baseUrl("http://localhost:8000") // Python service
                .build();
    }

    public float[] generateEmbedding(String text) {
        if (text == null || text.isBlank()) {
            return new float[0];
        }

        Map<String, String> body = Map.of("text", text);

        double[] embedding = client()
                .post()
                .uri("/embed")
                .bodyValue(body)
                .retrieve()
                .bodyToMono(JsonNode.class)
                .map(json -> {
                    List<Double> arr = new ArrayList<>();
                    for (JsonNode n : json.get("embedding")) {
                        arr.add(n.asDouble());
                    }
                    return arr.stream().mapToDouble(Double::doubleValue).toArray();
                })
                .block();

        // Convert to float[]
        float[] result = new float[embedding.length];
        for (int i = 0; i < embedding.length; i++) {
            result[i] = (float) embedding[i];
        }
        return result;
    }
}
