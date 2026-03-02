package com.tuwindi.famouk_backend.dto.request;

import com.tuwindi.famouk_backend.entity.enums.Niveau;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record FormationRequest(
        @NotBlank(message = "Le titre est obligatoire")
        @Size(max = 200, message = "Le titre ne peut pas dépasser 200 caractères")
        String titre,

        @NotBlank(message = "La description est obligatoire")
        String description,

        @NotBlank(message = "La catégorie est obligatoire")
        String categorie,

        @NotNull(message = "La durée estimée est obligatoire")
        @Positive(message = "La durée doit être positive")
        Integer dureeEstimee,
        Niveau niveau,
        Integer nombreModules
) {
}
