package com.tuwindi.famouk_backend.service;

import com.tuwindi.famouk_backend.entity.*;
import com.tuwindi.famouk_backend.entity.Module;
import com.tuwindi.famouk_backend.entity.enums.StatutProgression;
import com.tuwindi.famouk_backend.exception.BadRequestException;
import com.tuwindi.famouk_backend.exception.ResourceNotFoundException;
import com.tuwindi.famouk_backend.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ProgressionFormationService {

    private final ProgressionFormationRepository progressionFormationRepository;
    private final ProgressionModuleRepository progressionModuleRepository;
    private final ProgressionCoursRepository progressionCoursRepository;
    private final ApprenatRepository apprenatRepository;
    private final FormationRepository formationRepository;
    private final ModuleRepository moduleRepository;

    /**
     * Démarre une formation pour un utilisateur
     * Crée la progression et initialise les progressions modules
     */
    public ProgressionFormation demarrerFormation(String userId, Long formationId) {
        log.debug("Démarrage de la formation {} pour l'utilisateur {}", formationId, userId);

        // Vérifier si une progression existe déjà
        if (progressionFormationRepository.existsByApprenantIdAndFormationId(userId, formationId)) {
            log.info("Progression existante trouvée, reprise de la formation");
            return progressionFormationRepository.findByApprenantIdAndFormationId(userId, formationId)
                    .orElseThrow();
        }

        // Récupérer l'utilisateur et la formation
        Apprenat user = apprenatRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé"));
        Formation formation = formationRepository.findById(formationId)
                .orElseThrow(() -> new ResourceNotFoundException("Formation non trouvée"));

        if (!formation.getActive()) {
            throw new BadRequestException("Cette formation n'est pas active");
        }

        // Créer la progression formation
        ProgressionFormation progression = new ProgressionFormation(user, formation);
        progression.demarrer();
        progression = progressionFormationRepository.save(progression);

        // Initialiser les progressions modules
        List<Module> modules = moduleRepository.findByFormationIdOrderByOrdreAsc(formationId);
        for (Module module : modules) {
            ProgressionModule pm = new ProgressionModule(progression, module);
            pm = progressionModuleRepository.save(pm);

            // Initialiser les progressions cours
            List<Cours> coursList = module.getCours();
            for (Cours cours : coursList) {
                ProgressionCours pc = new ProgressionCours(pm, cours);
                progressionCoursRepository.save(pc);
            }
        }

        log.info("Formation démarrée avec succès : Progression ID {}", progression.getId());
        return progression;
    }

    /**
     * Récupère toutes les progressions d'un utilisateur
     */
    @Transactional(readOnly = true)
    public List<ProgressionFormation> getMesProgressions(String userId) {
        log.debug("Récupération des progressions pour l'utilisateur {}", userId);
        return progressionFormationRepository.findByApprenantId(userId);
    }

    /**
     * Récupère les formations en cours d'un utilisateur
     */
    @Transactional(readOnly = true)
    public List<ProgressionFormation> getFormationsEnCours(String userId) {
        log.debug("Récupération des formations en cours pour l'utilisateur {}", userId);
        return progressionFormationRepository.findFormationsEnCours(userId);
    }

    /**
     * Récupère les formations terminées d'un utilisateur
     */
    @Transactional(readOnly = true)
    public List<ProgressionFormation> getFormationsTerminees(String userId) {
        log.debug("Récupération des formations terminées pour l'utilisateur {}", userId);
        return progressionFormationRepository.findFormationsTerminees(userId);
    }

    /**
     * Récupère une progression spécifique
     */
    @Transactional(readOnly = true)
    public ProgressionFormation getProgression(Long progressionId) {
        log.debug("Récupération de la progression {}", progressionId);
        return progressionFormationRepository.findById(progressionId)
                .orElseThrow(() -> new ResourceNotFoundException("Progression non trouvée"));
    }

    /**
     * Récupère la progression d'un utilisateur pour une formation
     */
    @Transactional(readOnly = true)
    public ProgressionFormation getProgressionByUserAndFormation(String userId, Long formationId) {
        log.debug("Récupération de la progression formation {} pour l'utilisateur {}", formationId, userId);
        return progressionFormationRepository.findByApprenantIdAndFormationId(userId, formationId)
                .orElseThrow(() -> new ResourceNotFoundException("Aucune progression trouvée pour cette formation"));
    }

    /**
     * Met à jour la progression d'une formation
     * Recalcule le pourcentage basé sur les modules complétés
     */
    public ProgressionFormation mettreAJourProgression(Long progressionId) {
        log.debug("Mise à jour de la progression {}", progressionId);

        ProgressionFormation progression = getProgression(progressionId);
        progression.mettreAJourProgression();

        // Si tous les modules sont complétés, terminer la formation
        if (progression.getProgression() == 100 && progression.getStatut() == StatutProgression.EN_COURS) {
            progression.terminer();
            log.info("Formation terminée pour la progression {}", progressionId);
        }

        return progressionFormationRepository.save(progression);
    }

    /**
     * Ajoute du temps passé sur une formation
     */
    public void ajouterTemps(Long progressionId, int minutes) {
        ProgressionFormation progression = getProgression(progressionId);
        progression.ajouterTemps(minutes);
        progressionFormationRepository.save(progression);
    }

    /**
     * Calcule le temps total passé par un utilisateur sur toutes ses formations
     */
    @Transactional(readOnly = true)
    public Integer getTempsTotal(String userId) {
        Integer temps = progressionFormationRepository.calculateTotalTimeByApprenant(userId);
        return temps != null ? temps : 0;
    }

    /**
     * Calcule la progression moyenne d'un utilisateur
     */
    @Transactional(readOnly = true)
    public Double getProgressionMoyenne(String userId) {
        Double moyenne = progressionFormationRepository.calculateAverageProgressionByApprenant(userId);
        return moyenne != null ? moyenne : 0.0;
    }

    /**
     * Compte les formations terminées par un utilisateur
     */
    @Transactional(readOnly = true)
    public long countFormationsTerminees(String userId) {
        return progressionFormationRepository.countByApprenantIdAndStatut(userId, StatutProgression.TERMINE);
    }

    /**
     * Compte les formations en cours par un utilisateur
     */
    @Transactional(readOnly = true)
    public long countFormationsEnCours(String userId) {
        return progressionFormationRepository.countByApprenantIdAndStatut(userId, StatutProgression.EN_COURS);
    }

    /**
     * Vérifie si un utilisateur a commencé une formation
     */
    @Transactional(readOnly = true)
    public boolean hasStartedFormation(String userId, Long formationId) {
        return progressionFormationRepository.existsByApprenantIdAndFormationId(userId, formationId);
    }

    /**
     * Abandonne une formation (marque comme NON_COMMENCE)
     */
    public void abandonnerFormation(Long progressionId) {
        log.debug("Abandon de la progression {}", progressionId);
        
        ProgressionFormation progression = getProgression(progressionId);
        progression.setStatut(StatutProgression.NON_COMMENCE);
        progressionFormationRepository.save(progression);
        
        log.info("Formation abandonnée : Progression {}", progressionId);
    }
}
