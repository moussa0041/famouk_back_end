package com.tuwindi.famouk_backend.dto.request;

import jakarta.validation.constraints.NotNull;

public record ReponseUtilisateurRequestDTO (
        @NotNull(message = "L'ID de la question est obligatoire")
        Long questionId,
        // Pour QCM et Vrai/Faux
        Long reponseOptionId,
        // Pour réponse courte
        String reponseTexte
){
}
