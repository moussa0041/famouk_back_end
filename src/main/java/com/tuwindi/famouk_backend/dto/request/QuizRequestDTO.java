package com.tuwindi.famouk_backend.dto.request;

import jakarta.validation.constraints.*;

public record QuizRequestDTO(

        @NotBlank(message = "Le titre est obligatoire")
        @Size(max = 200, message = "Le titre ne peut pas dépasser 200 caractères")
        String titre,

        String description,

        @NotNull(message = "La durée est obligatoire")
        @Positive(message = "La durée doit être positive")
        Integer duree,

        @NotNull(message = "Le score minimum est obligatoire")
        @Min(value = 0, message = "Le score minimum doit être entre 0 et 100")
        @Max(value = 100, message = "Le score minimum doit être entre 0 et 100")
        Integer scoreMinimum,

        @NotNull(message = "Le nombre de tentatives est obligatoire")
        @Positive(message = "Le nombre de tentatives doit être positif")
        Integer nombreTentatives
) {
}
