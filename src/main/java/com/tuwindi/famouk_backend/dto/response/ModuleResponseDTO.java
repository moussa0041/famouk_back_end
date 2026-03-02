package com.tuwindi.famouk_backend.dto.response;

public record ModuleResponseDTO(
        Long id,
        String titre,
        String description,
        Integer ordre,
        Integer dureeEstimee,
        Integer nombreCours,
        Boolean hasQuiz
) {
}
