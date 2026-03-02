package com.tuwindi.famouk_backend.dto.response;

import com.tuwindi.famouk_backend.entity.ProgressionFormation;
import com.tuwindi.famouk_backend.entity.enums.StatutProgression;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;


public record ProgressionFormationResponseDTO (
        Long id,
        Long apprenantId,
        FormationResponse formation,
        StatutProgression statut,
        Integer progression,
        LocalDateTime dateDebut,
        LocalDateTime dateFin,
        Integer tempsTotal
) {

}
