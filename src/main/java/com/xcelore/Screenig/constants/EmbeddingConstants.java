package com.xcelore.Screenig.constants;

import java.util.Set;

public final class EmbeddingConstants {
    
    private EmbeddingConstants() {
        // Utility class
    }
    
    public static final Set<String> TEXT_EMBEDDING_FIELDS = Set.of(
            "name", "shortName", "father", "mother", "spouse"
    );
    
    public static final String FACE_EMBEDDING_FIELD = "imageUrl";
    public static final String COMBINED_VECTOR_NAME = "combined";
    
    public static final int TEXT_EMBEDDING_DIMENSION = 512;
    public static final int FACE_EMBEDDING_DIMENSION = 128;
}