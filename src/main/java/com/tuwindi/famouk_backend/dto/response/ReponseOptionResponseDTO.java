package com.tuwindi.famouk_backend.dto.response;

public record ReponseOptionResponseDTO(
        Long id,
        String texte,
        Boolean estCorrecte
) {
}
