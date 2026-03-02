package com.tuwindi.famouk_backend.service;

import com.tuwindi.famouk_backend.entity.ProgressionCours;
import com.tuwindi.famouk_backend.entity.ProgressionFormation;
import com.tuwindi.famouk_backend.entity.ProgressionModule;
import com.tuwindi.famouk_backend.entity.enums.StatutProgression;
import com.tuwindi.famouk_backend.exception.ResourceNotFoundException;
import com.tuwindi.famouk_backend.repository.ProgressionCoursRepository;
import com.tuwindi.famouk_backend.repository.ProgressionFormationRepository;
import com.tuwindi.famouk_backend.repository.ProgressionModuleRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ProgressionCoursService {

    private final ProgressionCoursRepository progressionCoursRepository;
    private final ProgressionModuleRepository progressionModuleRepository;
    private final ProgressionFormationRepository progressionFormationRepository;

    public ProgressionCours marquerCoursVuParUtilisateurEtCours(String userId, Long coursId) {
        log.debug("Recherche de la progression pour l'utilisateur {} et le cours {}", userId, coursId);

        // Trouver la ProgressionCours
        ProgressionCours progressionCours = progressionCoursRepository
                .findByUserIdAndCoursId(userId, coursId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Aucune progression trouvée pour l'utilisateur " + userId +
                                " et le cours " + coursId
                ));

        // Marquer comme vu
        progressionCours.marquerVu();
        progressionCours = progressionCoursRepository.save(progressionCours);

        log.info("✅ Cours {} marqué comme vu pour l'utilisateur {}", coursId, userId);

        // ⭐ Mise à jour SÉCURISÉE des progressions
        mettreAJourProgressionModuleSafe(progressionCours.getProgressionModule().getId());

        return progressionCours;
    }

    /**
     * ⭐ Version sécurisée qui recharge les données depuis la DB
     */
    private void mettreAJourProgressionModuleSafe(Long progressionModuleId) {
        // Recharger le module avec un COUNT au lieu de charger toute la collection
        Long totalCours = progressionCoursRepository.countByProgressionModuleId(progressionModuleId);
        Long coursVus = progressionCoursRepository.countByProgressionModuleIdAndVuTrue(progressionModuleId);

        ProgressionModule pm = progressionModuleRepository.findById(progressionModuleId)
                .orElseThrow(() -> new ResourceNotFoundException("ProgressionModule non trouvée"));

        // Calculer sans itérer sur la collection
        if (totalCours > 0) {
            int progressionCours = (int) ((coursVus * 80) / totalCours);
            int progressionQuiz = (pm.getScoreQuiz() != null && pm.getComplete()) ? 20 : 0;
            pm.setProgression(Math.min(100, progressionCours + progressionQuiz));
        }

        progressionModuleRepository.save(pm);

        // Mise à jour de la formation
        mettreAJourProgressionFormationAvecMoyenne(pm.getProgressionFormation().getId());
    }

    /**
     * ⭐ Version sécurisée pour la formation
     */
    private void mettreAJourProgressionFormationAvecMoyenne(Long progressionFormationId) {
        log.debug("Mise à jour de la progression formation {}", progressionFormationId);

        // Calculer la moyenne directement en SQL
        Double progressionMoyenne = progressionModuleRepository
                .calculateAverageProgression(progressionFormationId);

        if (progressionMoyenne == null) {
            log.warn("Aucune progression calculée pour la formation {}", progressionFormationId);
            return;
        }

        ProgressionFormation pf = progressionFormationRepository.findById(progressionFormationId)
                .orElseThrow(() -> new ResourceNotFoundException("ProgressionFormation non trouvée"));

        pf.setProgression((int) Math.round(progressionMoyenne));

        log.info("✅ Formation progression: {}%", pf.getProgression());

        if (pf.getProgression() >= 100 && pf.getStatut() == StatutProgression.EN_COURS) {
            pf.terminer();
            log.info("🎉 Formation TERMINÉE !");
        }

        progressionFormationRepository.save(pf);
    }
}
