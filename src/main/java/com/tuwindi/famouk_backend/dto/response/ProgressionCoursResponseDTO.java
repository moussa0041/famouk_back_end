package com.tuwindi.famouk_backend.dto.response;

import com.tuwindi.famouk_backend.entity.ProgressionCours;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProgressionCoursResponseDTO {
    private Long id;
    private Long coursId;
    private String coursTitre;
    private Boolean vu;
    private LocalDateTime dateVu;
    private Integer tempsPasse; // en secondes
    private Integer tempsEnMinutes;

    public ProgressionCoursResponseDTO(ProgressionCours progressionCours) {
        this.id = progressionCours.getId();
        this.coursId = progressionCours.getCours().getId();
        this.coursTitre = progressionCours.getCours().getTitre();
        this.vu = progressionCours.getVu();
        this.dateVu = progressionCours.getDateVu();
        this.tempsPasse = progressionCours.getTempsPasse();
        this.tempsEnMinutes = progressionCours.getTempsEnMinutes();
    }
}
