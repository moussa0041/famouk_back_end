package com.tuwindi.famouk_backend.dto.request;

import com.tuwindi.famouk_backend.entity.enums.TypeQuestion;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

public record QuestionRequestDTO(
        @NotBlank(message = "Le texte de la question est obligatoire")
        String texte,

        @NotNull(message = "Le type de question est obligatoire")
        TypeQuestion type,

        @NotNull(message = "Le nombre de points est obligatoire")
        @Positive(message = "Les points doivent être positifs")
        Integer points,

        List<ReponseOptionRequestDTO> reponseOptions
) {
}
