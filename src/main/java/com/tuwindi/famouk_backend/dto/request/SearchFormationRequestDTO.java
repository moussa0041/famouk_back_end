package com.tuwindi.famouk_backend.dto.request;

public record SearchFormationRequestDTO(
        String keyword,
        String categorie,
        String niveau,
        Integer maxDuree
) {
}
