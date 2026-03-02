package com.tuwindi.famouk_backend.dto.response;

import com.tuwindi.famouk_backend.entity.enums.Niveau;

import java.time.LocalDateTime;
import java.util.List;

public record FormationResponse(
        Long id,
        String titre,
        String description,
        String imageUrl,
        String categorie,
        Integer dureeEstimee,
        String niveau,
        Boolean active,
        LocalDateTime dateCreation,
        Integer nombreModules
) {
}
