package com.xcelore.Screenig.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class FaceEmbeddingResponse {
    private List<Double> embedding;
    private Integer dimension;
}