package com.tuwindi.famouk_backend.dto.response;

import java.time.LocalDate;
import java.util.List;

public record EventResponse(
        String id,
        String titre,
        String description,
        LocalDate dateDebutEvent,
        LocalDate dateFinEvent,
        String organisateur,
        String categorieId,
        String lieu,
        List<MediaResponseDTO> media,
        boolean active
) {
}
