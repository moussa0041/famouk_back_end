package com.tuwindi.famouk_backend.dto.response;

public record MediaResponseDTO(
        long id,
        String fileName,
        String fileType,
        String filePath,
        String webPath
) {
}
