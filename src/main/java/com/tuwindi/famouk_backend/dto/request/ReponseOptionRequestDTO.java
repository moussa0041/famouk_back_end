package com.tuwindi.famouk_backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ReponseOptionRequestDTO(
        @NotBlank(message = "Le texte de la réponse est obligatoire")
        String texte,
        @NotNull(message = "La réponse doit être marquée comme correcte ou incorrecte")
        Boolean estCorrecte
) {
}
