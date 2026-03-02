package com.tuwindi.famouk_backend.dto.response;

import java.time.LocalDateTime;

public record TentativeQuizResponseDTO(
        Long id,
        LocalDateTime dateTentative,
        Integer score,
        Integer tempsPasse,
        Boolean reussi,
        Integer nombreReponsesCorrectes,
        Integer nombreQuestions
) {
}
