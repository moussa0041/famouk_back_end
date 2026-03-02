package com.tuwindi.famouk_backend.dto.request;

import com.tuwindi.famouk_backend.entity.enums.TypeCategorie;

public record CategorieRequest(
        String nom,
        TypeCategorie typeCategorie,
        String description
) {
}
