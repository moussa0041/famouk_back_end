package com.tuwindi.famouk_backend.controller;

import com.tuwindi.famouk_backend.dto.mapper.CertificatMapper;
import com.tuwindi.famouk_backend.dto.response.CertificatResponseDTO;
import com.tuwindi.famouk_backend.entity.Certificat;
import com.tuwindi.famouk_backend.service.CertificatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/certificats")
@RequiredArgsConstructor
@Slf4j
public class CertificatController {
    private final CertificatService certificatService;
    private final CertificatMapper certificatMapper;

    @PostMapping
    public ResponseEntity<CertificatResponseDTO> genererCertificat(
            @RequestParam String userId,
            @RequestParam Long formationId) {

        log.info("Génération d'un certificat pour l'utilisateur {} et la formation {}", userId, formationId);

        Certificat certificat = certificatService.genererCertificat(userId, formationId);

        CertificatResponseDTO certificatResponseDTO = certificatMapper.toResponse(certificat);

        return ResponseEntity.status(HttpStatus.CREATED).body(certificatResponseDTO);
    }

    /**
     * Récupère un certificat par ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<CertificatResponseDTO> getCertificatById(@PathVariable Long id) {
        log.info("Récupération du certificat {}", id);

        Certificat certificat = certificatService.getCertificatById(id);

        CertificatResponseDTO certificatResponseDTO = certificatMapper.toResponse(certificat);

        return ResponseEntity.ok(certificatResponseDTO);
    }

    /**
     * Récupère un certificat par son numéro
     */
    @GetMapping("/numero/{numCertificat}")
    public ResponseEntity<CertificatResponseDTO> getCertificatByNumero(
            @PathVariable String numCertificat) {

        log.info("Récupération du certificat {}", numCertificat);

        Certificat certificat = certificatService.getCertificatByNumero(numCertificat);
        CertificatResponseDTO certificatResponseDTO = certificatMapper.toResponse(certificat);
        return ResponseEntity.ok(certificatResponseDTO);
    }

    /**
     * Récupère tous les certificats d'un utilisateur
     */
    @GetMapping("/mes-certificats")
    public ResponseEntity<List<CertificatResponseDTO>> getMesCertificats(
            @RequestParam String userId) {

        log.info("Récupération des certificats de l'utilisateur {}", userId);

        List<CertificatResponseDTO> certificats = certificatService.getMesCertificats(userId)
                .stream()
                .map(certificatMapper::toResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(certificats);
    }

    /**
     * Récupère les certificats d'une formation
     */
    @GetMapping("/formation/{formationId}")
    public ResponseEntity<List<CertificatResponseDTO>> getCertificatsByFormation(
            @PathVariable Long formationId) {

        log.info("Récupération des certificats de la formation {}", formationId);

        List<CertificatResponseDTO> certificats = certificatService
                .getCertificatsByFormation(formationId)
                .stream()
                .map(certificatMapper::toResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(certificats);
    }

    /**
     * Vérifie l'authenticité d'un certificat
     */
    @GetMapping("/verifier/{numCertificat}")
    public ResponseEntity<Map<String, Object>> verifierCertificat(
            @PathVariable String numCertificat) {

        log.info("Vérification du certificat {}", numCertificat);

        boolean valide = certificatService.verifierCertificat(numCertificat);

        Map<String, Object> response = new HashMap<>();
        response.put("numCertificat", numCertificat);
        response.put("valide", valide);

        if (valide) {
            Certificat certificat = certificatService.getCertificatByNumero(numCertificat);
            response.put("nomUtilisateur", certificat.getNomCompletUtilisateur());
            response.put("formation", certificat.getTitreFormation());
            response.put("dateEmission", certificat.getDateEmission());
        }

        return ResponseEntity.ok(response);
    }

    /**
     * Met à jour l'URL du PDF
     */
    @PutMapping("/{id}/pdf")
    public ResponseEntity<CertificatResponseDTO> updatePdfUrl(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {

        log.info("Mise à jour du PDF du certificat {}", id);

        String pdfUrl = request.get("pdfUrl");
        Certificat updated = certificatService.updatePdfUrl(id, pdfUrl);
        CertificatResponseDTO certificatResponseDTO = certificatMapper.toResponse(updated);
        return ResponseEntity.ok(certificatResponseDTO);
    }

    /**
     * Invalide un certificat (admin uniquement)
     */
    @PutMapping("/{id}/invalider")
    public ResponseEntity<Void> invaliderCertificat(@PathVariable Long id) {
        log.warn("Invalidation du certificat {}", id);

        certificatService.invaliderCertificat(id);
        return ResponseEntity.ok().build();
    }

    /**
     * Compte les certificats d'un utilisateur
     */
    @GetMapping("/count")
    public ResponseEntity<Map<String, Long>> countCertificats(@RequestParam String userId) {
        long count = certificatService.countCertificats(userId);

        Map<String, Long> response = new HashMap<>();
        response.put("nombreCertificats", count);

        return ResponseEntity.ok(response);
    }

    /**
     * Récupère le classement des formations par nombre de certificats
     */
    @GetMapping("/stats/top-formations")
    public ResponseEntity<List<Object[]>> getTopFormations() {
        log.info("Récupération du classement des formations");

        List<Object[]> topFormations = certificatService.getTopFormationsByCertificats();
        return ResponseEntity.ok(topFormations);
    }
}
