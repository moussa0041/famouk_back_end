package com.tuwindi.famouk_backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record ModuleRequestDTO(
        @NotBlank(message = "Le titre est obligatoire")
        @Size(max = 200, message = "Le titre ne peut pas dépasser 200 caractères")
        String titre,
        String description,
        Integer ordre,
        @NotNull(message = "La durée estimée est obligatoire")
        @Positive(message = "La durée doit être positive")
        Integer dureeEstimee,
        Integer nombreCours
) {
}
