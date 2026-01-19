package com.xcelore.Screenig.document;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SanctionDocument {
    private String firstName;
    private String secondName;
    private String thirdName;
    private String fourthName;
    private String referenceNumber;
    private String comments1;
    private String designationValue;
    private String gender;
    private String nationalityValue;
    private String titleValue;
    private List<Alias> aliases;
    private Address address;
    private DateOfBirth dateOfBirth;
    private PlaceOfBirth placeOfBirth;
    private List<DocumentInfo> documents;
    private String action;
    private String source;

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class Alias {
        private String aliasName;
        private String cityOfBirth;
        private String countryOfBirth;
        private String dateOfBirth;
    }
    @Data @NoArgsConstructor @AllArgsConstructor
    public static class Address {
        private String country;
        private String city;
        private String stateProvince;
        private String street;
        private String zipCode;
    }
    @Data @NoArgsConstructor @AllArgsConstructor
    public static class DateOfBirth {
        private String year;
        private String date;
        private String fromYear;
        private String toYear;
    }
    @Data @NoArgsConstructor @AllArgsConstructor
    public static class PlaceOfBirth {
        private String country;
        private String city;
        private String stateProvince;
        private String street;
    }
    @Data @NoArgsConstructor @AllArgsConstructor
    public static class DocumentInfo {
        private String typeOfDocument;
        private String typeOfDocument2;
        private String number;
        private String issuingCountry;
    }
}