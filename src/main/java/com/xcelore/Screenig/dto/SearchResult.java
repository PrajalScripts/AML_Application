package com.xcelore.Screenig.dto;

import lombok.Data;
import lombok.Builder;
import java.util.Map;

@Data
@Builder
public class SearchResult {
    private String pepId;
    private String name;
    private String shortName;
    private String father;
    private String mother;
    private String spouse;
    private double overallScore;
    private Map<String, Double> fieldScores;
    private String matchExplanation;
}