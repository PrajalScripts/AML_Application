package com.xcelore.Screenig.dto;


import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CustomerRecord {
    private String id;
    private String name;
    private String address;
    private String dateOfBirth;
    private String email;
    private String phoneNumber;
    private String motherName;
    private String fatherName;
    private String imageUrl;
}
