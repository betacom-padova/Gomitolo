package com.gomitolo.be.dto.output;

import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ToString
public class CatDTO {
    
    private Integer idCat; // <--- Aggiunto per permettere al frontend di identificare il gatto
    
    private String name;
    private LocalDate birthYear;
    private Boolean gender;
    private Integer shelterEntryYear;
    private Boolean sterilized;
    private String imageUrl;
    private String description;
    private Boolean adopted;
}
