package com.tuwindi.famouk_backend.dto.request;

import java.time.LocalDate;

public record EventRequest(
        String titre,
        String description,
        LocalDate dateDebutEvent,
        LocalDate dateFinEvent,
        String organisateur,
        String categorieId,
        String lieu
) {
}
