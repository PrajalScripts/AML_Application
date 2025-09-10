package com.xcelore.Screenig.document;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.xcelore.Screenig.utill.PepUtils;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;


@Data
@Slf4j
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PepDocument
{
    private String pepId;
    private String name;
    private String shortName;
    private List<String> designation;
    private List<String> party;
    private String birthDate;
    private String gender;
    private String imageUrl;
    private String father;
    private String mother;
    private String spouse;
    private List<String> relatives;
    private String source;


    @JsonProperty("birthDate")
    public void setBirthDate(String birthDate){
        if(birthDate!=null){
            this.birthDate= PepUtils.normalizeDate(birthDate);
        }
        else {
            this.birthDate=null;
        }
    }
}

