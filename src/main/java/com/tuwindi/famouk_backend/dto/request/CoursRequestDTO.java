package com.tuwindi.famouk_backend.dto.request;

import com.tuwindi.famouk_backend.entity.enums.TypeContenu;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CoursRequestDTO(
        @NotBlank(message = "Le titre est obligatoire")
        @Size(max = 200, message = "Le titre ne peut pas dépasser 200 caractères")
        String titre,
        String contenu,
        @NotNull(message = "Le type de contenu est obligatoire")
        TypeContenu typeContenu,
        String videoUrl,
        String documentUrl,
        Integer ordre
) {
}
