package com.tuwindi.famouk_backend.dto.response;

import java.util.List;

public record BlogResponse (
        String id,
        String titre,
        String description,
        String auteur,
        CategorieResponse categorieResponse,
        String dateCreation,
        String datePublication,
        List<MediaResponseDTO> media,
        boolean active
) {
}
