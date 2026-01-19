package com.xcelore.Screenig.util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class DataConversionUtil {
    
    private static final Set<String> TEXT_FIELDS = Set.of("name", "shortName", "father", "mother", "spouse");
    
    public static List<Float> floatArrayToList(float[] array) {
        List<Float> list = new ArrayList<>();
        for (float f : array) {
            list.add(f);
        }
        return list;
    }
    
    public static Map<String, String> normalizeQueryParams(Map<String, String> queryParams) {
        Map<String, String> normalized = new HashMap<>();
        for (Map.Entry<String, String> entry : queryParams.entrySet()) {
            normalized.put(entry.getKey(), normalizeFieldValue(entry.getKey(), entry.getValue()));
        }
        return normalized;
    }
    
    private static String normalizeFieldValue(String fieldName, String value) {
        if (value == null) {
            return null;
        }
        return TEXT_FIELDS.contains(fieldName) ? value.toLowerCase().trim() : value;
    }
    
    public static boolean isValidValue(String value) {
        return value != null && !value.trim().isEmpty() && !"null".equalsIgnoreCase(value.trim());
    }
}