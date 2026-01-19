package com.xcelore.Screenig.controller;

import com.xcelore.Screenig.dto.FaceEmbeddingRequest;
import com.xcelore.Screenig.dto.FaceEmbeddingResponse;
import com.xcelore.Screenig.response.GenericResponse;
import com.xcelore.Screenig.service.FaceEmbeddingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/face")
@RequiredArgsConstructor
@Slf4j
public class FaceEmbeddingController {

    private final FaceEmbeddingService faceEmbeddingService;

    @PostMapping("/embedding")
    public ResponseEntity<GenericResponse<FaceEmbeddingResponse>> generateFaceEmbedding(
            @Valid @RequestBody FaceEmbeddingRequest request) {
        
        try {
            List<Double> embedding = faceEmbeddingService.generateFaceEmbedding(request.getImageUrl());
            
            if (embedding != null) {
                FaceEmbeddingResponse response = FaceEmbeddingResponse.builder()
                        .embedding(embedding)
                        .dimension(embedding.size())
                        .build();
                        
                return ResponseEntity.ok(GenericResponse.<FaceEmbeddingResponse>builder()
                        .success(true)
                        .message("Face embedding generated successfully")
                        .data(response)
                        .build());
            }
            
            return ResponseEntity.ok(GenericResponse.<FaceEmbeddingResponse>builder()
                    .success(false)
                    .message("Failed to generate face embedding")
                    .build());
                    
        } catch (Exception e) {
            log.error("Error generating face embedding for URL: {}", request.getImageUrl(), e);
            return ResponseEntity.ok(GenericResponse.<FaceEmbeddingResponse>builder()
                    .success(false)
                    .message("Error generating face embedding: " + e.getMessage())
                    .build());
        }
    }
}