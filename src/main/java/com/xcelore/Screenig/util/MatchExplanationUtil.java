package com.xcelore.Screenig.util;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MatchExplanationUtil {
    
    public static String generateMatchExplanation(Map<String, Double> fieldScores) {
        List<String> explanations = new ArrayList<>();
        
        for (Map.Entry<String, Double> entry : fieldScores.entrySet()) {
            String field = entry.getKey();
            double score = entry.getValue();
            
            if (score >= 0.9) {
                explanations.add(formatFieldName(field) + " exact match (" + Math.round(score * 100) + "%)");
            } else if (score >= 0.7) {
                explanations.add(formatFieldName(field) + " high similarity (" + Math.round(score * 100) + "%)");
            } else if (score > 0.5) {
                explanations.add(formatFieldName(field) + " slight similarity (" + Math.round(score * 100) + "%)");
            }
        }
        
        return explanations.isEmpty() ? "Low similarity match" : String.join(", ", explanations);
    }
    
    private static String formatFieldName(String field) {
        return switch (field) {
            case "name" -> "Name";
            case "shortName" -> "Short Name";
            case "father" -> "Father";
            case "mother" -> "Mother";
            case "spouse" -> "Spouse";
            case "imageUrl" -> "Image";
            default -> field;
        };
    }
}