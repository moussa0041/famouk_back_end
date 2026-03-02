package com.tuwindi.famouk_backend.dto.response;

import java.time.LocalDateTime;

public record CertificatResponseDTO(
        Long id,
        Long formationId,
        String numCertificat,
        LocalDateTime dateEmission,
        String urlPdf,
        Boolean verifie,
        String nomUtilisateur,
        String prenomUtilisateur,
        String titreFormation
) {
}
