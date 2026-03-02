package com.tuwindi.famouk_backend.dto.response;

import com.tuwindi.famouk_backend.entity.enums.TypeQuestion;

import java.util.List;

public record QuestionResponseDTO(
        Long id,
        String texte,
        TypeQuestion type,
        Integer points,
        List<ReponseOptionResponseDTO> reponseOptions
) {
}
