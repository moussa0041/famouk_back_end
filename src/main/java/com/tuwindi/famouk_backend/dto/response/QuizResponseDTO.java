package com.tuwindi.famouk_backend.dto.response;

import java.util.List;

public record QuizResponseDTO(
        Long id,
        String titre,
        String description,
        Integer duree,
        Integer scoreMinimum,
        Integer nombreTentatives,
        Integer nombreQuestions,
        Integer pointsTotal,
        List<QuestionResponseDTO> questions
) {
}
