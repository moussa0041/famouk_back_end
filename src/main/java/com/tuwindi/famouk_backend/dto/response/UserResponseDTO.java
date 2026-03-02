package com.tuwindi.famouk_backend.dto.response;

import java.time.LocalDateTime;
import java.util.UUID;

public record UserResponseDTO(
        String id,
        String nom,
        String prenom,
        String email,
        String telephone,
        String role,
        boolean active
) {
}
