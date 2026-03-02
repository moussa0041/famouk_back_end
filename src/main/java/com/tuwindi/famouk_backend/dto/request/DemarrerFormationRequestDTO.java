package com.tuwindi.famouk_backend.dto.request;

import jakarta.validation.constraints.NotNull;

public record DemarrerFormationRequestDTO (
        @NotNull(message = "L'ID de la formation est obligatoire")
        Long formationId
){
}
