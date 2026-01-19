package com.xcelore.Screenig.document;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.xcelore.Screenig.util.PepUtils;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "pep_document")
@Data
@Slf4j
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PepDocument {
    
    @Id
    @Column(name = "pep_id")
    private String pepId;
    
    private String name;
    
    @Column(name = "short_name")
    private String shortName;
    
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private List<String> designation;
    
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private List<String> party;
    
    @Column(name = "birth_date")
    private LocalDate birthDate;
    
    private String gender;
    
    @Column(name = "image_url")
    private String imageUrl;
    
    private String father;
    private String mother;
    private String spouse;
    private String email;
    
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private List<String> relatives;
    
    @Column(name = "source_url")
    private String sourceUrl;
    
    @Column(name = "root_id")
    private String rootId;
    
    @Column(name = "root_caption")
    private String rootCaption;
    
    @Column(name = "root_schema")
    private String rootSchema;
    
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "root_referents", columnDefinition = "jsonb")
    private List<String> rootReferents;
    
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "root_datasets", columnDefinition = "jsonb")
    private List<String> rootDatasets;
    
    @Column(name = "root_first_seen")
    private LocalDateTime rootFirstSeen;
    
    @Column(name = "root_last_seen")
    private LocalDateTime rootLastSeen;
    
    @Column(name = "root_last_change")
    private LocalDateTime rootLastChange;
    
    @Column(name = "root_target")
    private Boolean rootTarget;

    @JsonProperty("birthDate")
    public void setBirthDate(String birthDate) {
        if (birthDate != null) {
            this.birthDate = LocalDate.parse(PepUtils.normalizeDate(birthDate));
        } else {
            this.birthDate = null;
        }
    }
}