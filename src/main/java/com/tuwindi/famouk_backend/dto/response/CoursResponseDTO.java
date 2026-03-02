package com.tuwindi.famouk_backend.dto.response;

import com.tuwindi.famouk_backend.entity.enums.TypeContenu;

public record CoursResponseDTO(
        Long id,
        String titre,
        String contenu,
        TypeContenu typeContenu,
        String videoUrl,
        String documentUrl,
        Integer ordre
) {
}
