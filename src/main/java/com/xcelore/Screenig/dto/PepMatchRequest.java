package com.xcelore.Screenig.dto;

import com.xcelore.Screenig.document.PepDocument;
import lombok.Data;

@Data
public class PepMatchRequest {
    private PepDocument pep;
    private int k = 5;
}