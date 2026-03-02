package com.tuwindi.famouk_backend.dto.response;

import java.time.LocalDateTime;

public record ProgressionModuleResponseDTO(
        Long id,
        Long moduleId,
        String moduleTitre,
        Boolean complete,
        Integer progression,
        Integer scoreQuiz,
        LocalDateTime dateDebut,
        LocalDateTime dateFin
) {
}
