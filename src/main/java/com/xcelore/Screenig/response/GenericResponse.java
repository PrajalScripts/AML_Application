package com.xcelore.Screenig.response;

import lombok.*;

import java.util.Map;

@Data
@Builder
public class GenericResponse<T> {
    private Boolean success;
    private T data;
    private Map<String,Object> error;
    private Integer statusCode;
    private String message;
}

