package com.tuwindi.famouk_backend.dto.request;

public record BlogRequest(
        String titre,
        String description,
        String categorieId,
        String auteur
) {
}
