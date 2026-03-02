package com.tuwindi.famouk_backend.service;

import com.tuwindi.famouk_backend.entity.Apprenat;
import com.tuwindi.famouk_backend.entity.Certificat;
import com.tuwindi.famouk_backend.entity.Formation;
import com.tuwindi.famouk_backend.entity.ProgressionFormation;
import com.tuwindi.famouk_backend.exception.BadRequestException;
import com.tuwindi.famouk_backend.exception.ResourceNotFoundException;
import com.tuwindi.famouk_backend.repository.ApprenatRepository;
import com.tuwindi.famouk_backend.repository.CertificatRepository;
import com.tuwindi.famouk_backend.repository.FormationRepository;
import com.tuwindi.famouk_backend.repository.ProgressionFormationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CertificatService {

    private final CertificatRepository certificatRepository;
    private final ProgressionFormationRepository progressionFormationRepository;
    private final ApprenatRepository userRepository;
    private final FormationRepository formationRepository;

    /**
     * Génère un certificat pour une formation terminée
     */
    public Certificat genererCertificat(String userId, Long formationId) {
        log.debug("Génération du certificat pour l'utilisateur {} et la formation {}", userId, formationId);

        // Vérifier si le certificat existe déjà
        if (certificatRepository.existsByApprenantIdAndFormationId(userId, formationId)) {
            return certificatRepository.findByApprenantIdAndFormationId(userId, formationId)
                    .orElseThrow();
        }

        // Vérifier que la formation est terminée
        ProgressionFormation progression = progressionFormationRepository
                .findByApprenantIdAndFormationId(userId, formationId)
                .orElseThrow(() -> new ResourceNotFoundException("Aucune progression trouvée"));

        if (!progression.isTermine()) {
            throw new BadRequestException("La formation n'est pas encore terminée");
        }

        Apprenat user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé"));
        Formation formation = formationRepository.findById(formationId)
                .orElseThrow(() -> new ResourceNotFoundException("Formation non trouvée"));

        // Créer le certificat
        Certificat certificat = new Certificat(user, formation, progression);
        certificat = certificatRepository.save(certificat);

        log.info("Certificat généré : {}", certificat.getNumCertificat());
        return certificat;
    }

    /**
     * Récupère les certificats d'un utilisateur
     */
    @Transactional(readOnly = true)
    public List<Certificat> getMesCertificats(String userId) {
        return certificatRepository.findByApprenantIdOrderByDateEmissionDesc(userId);
    }

    /**
     * Récupère un certificat par son numéro
     */
    @Transactional(readOnly = true)
    public Certificat getCertificatByNumero(String numCertificat) {
        return certificatRepository.findByNumCertificat(numCertificat)
                .orElseThrow(() -> new ResourceNotFoundException("Certificat non trouvé"));
    }

    /**
     * Compte le nombre de certificats d'un utilisateur
     */
    @Transactional(readOnly = true)
    public long countCertificats(String userId) {
        return certificatRepository.countByApprenantId(userId);
    }

    @Transactional(readOnly = true)
    public Certificat getCertificatById(Long id) {
        log.debug("Récupération du certificat ID : {}", id);
        return certificatRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Certificat non trouvé avec l'ID : " + id));
    }

    @Transactional(readOnly = true)
    public boolean verifierCertificat(String numCertificat) {
        boolean exists = certificatRepository.existsByNumCertificat(numCertificat);
        log.debug("Vérification du certificat {} : {}", numCertificat, exists ? "VALIDE" : "INVALIDE");
        return exists;
    }


    /**
     * Récupère les certificats d'une formation
     */
    @Transactional(readOnly = true)
    public List<Certificat> getCertificatsByFormation(Long formationId) {
        log.debug("Récupération des certificats de la formation {}", formationId);
        return certificatRepository.findByFormationId(formationId);
    }

    /**
     * Met à jour l'URL du PDF du certificat
     */
    public Certificat updatePdfUrl(Long certificatId, String pdfUrl) {
        log.debug("Mise à jour de l'URL PDF du certificat {}", certificatId);

        Certificat certificat = getCertificatById(certificatId);
        certificat.setUrlPdf(pdfUrl);

        Certificat updated = certificatRepository.save(certificat);
        log.info("URL PDF mise à jour pour le certificat {}", certificatId);
        return updated;
    }

    /**
     * Marque un certificat comme non vérifié (pour invalidation)
     */
    public void invaliderCertificat(Long certificatId) {
        log.debug("Invalidation du certificat {}", certificatId);

        Certificat certificat = getCertificatById(certificatId);
        certificat.marquerCommeNonVerifie();
        certificatRepository.save(certificat);

        log.warn("Certificat invalidé : {}", certificat.getNumCertificat());
    }

    /**
     * Récupère les statistiques des certificats
     */
    @Transactional(readOnly = true)
    public List<Object[]> getTopFormationsByCertificats() {
        log.debug("Récupération du classement des formations par certificats");
        return certificatRepository.findTopFormationsByCertificats();
    }
}
