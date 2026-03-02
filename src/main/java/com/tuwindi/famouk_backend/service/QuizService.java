package com.tuwindi.famouk_backend.service;

import com.tuwindi.famouk_backend.dto.mapper.TentativeQuizMapper;
import com.tuwindi.famouk_backend.dto.request.ReponseUtilisateurRequestDTO;
import com.tuwindi.famouk_backend.dto.response.TentativeQuizResponseDTO;
import com.tuwindi.famouk_backend.entity.*;
import com.tuwindi.famouk_backend.entity.Module;
import com.tuwindi.famouk_backend.entity.enums.StatutProgression;
import com.tuwindi.famouk_backend.exception.BadRequestException;
import com.tuwindi.famouk_backend.exception.ResourceNotFoundException;
import com.tuwindi.famouk_backend.repository.*;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class QuizService {

    private final QuizRepository quizRepository;
    private final TentativeQuizRepository tentativeQuizRepository;
    private final ReponseUtilisateurRepository reponseUtilisateurRepository;
    private final QuestionRepository questionRepository;
    private final ApprenatRepository userRepository;
    private final ModuleRepository moduleRepository;
    private final ProgressionModuleRepository progressionModuleRepository;
    private final ProgressionFormationRepository progressionFormationRepository;
    private final TentativeQuizMapper tentativeQuizMapper;
    private final ProgressionCoursRepository progressionCoursRepository;
    private final CertificatService certificatService;

    /**
     * Crée un nouveau quiz
     */
    public Quiz createQuiz(Long moduleId, Quiz quiz) {
        log.debug("Création d'un nouveau quiz pour le module ID : {}", moduleId);

        Module module = moduleRepository.findById(moduleId)
                .orElseThrow(() -> new ResourceNotFoundException("Module non trouvé"));

        quiz.setModule(module);

        Quiz savedQuiz = quizRepository.save(quiz);
        log.info("Quiz créé avec succès : ID {}", savedQuiz.getId());
        return savedQuiz;
    }

    /**
     * Récupère un quiz par ID
     */
    @Transactional(readOnly = true)
    public Quiz getQuizById(Long id) {
        log.debug("Récupération du quiz ID : {}", id);
        return quizRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz non trouvé avec l'ID : " + id));
    }

    /**
     * Récupère le quiz d'un module
     */
    @Transactional(readOnly = true)
    public Quiz getQuizByModule(Long moduleId) {
        log.debug("Récupération du quiz du module ID : {}", moduleId);
        return quizRepository.findByModuleId(moduleId)
                .orElseThrow(() -> new ResourceNotFoundException("Aucun quiz trouvé pour ce module"));
    }

    /**
     * Met à jour un quiz
     */
    public Quiz updateQuiz(Long id, Quiz quizDetails) {
        log.debug("Mise à jour du quiz ID : {}", id);

        Quiz quiz = getQuizById(id);

        quiz.setTitre(quizDetails.getTitre());
        quiz.setDescription(quizDetails.getDescription());
        quiz.setDuree(quizDetails.getDuree());
        quiz.setScoreMinimum(quizDetails.getScoreMinimum());
        quiz.setNombreTentatives(quizDetails.getNombreTentatives());

        Quiz updatedQuiz = quizRepository.save(quiz);
        log.info("Quiz mis à jour avec succès : ID {}", updatedQuiz.getId());
        return updatedQuiz;
    }

    /**
     * Supprime un quiz
     */
    public void deleteQuiz(Long id) {
        log.debug("Suppression du quiz ID : {}", id);

        if (!quizRepository.existsById(id)) {
            throw new ResourceNotFoundException("Quiz non trouvé avec l'ID : " + id);
        }

        quizRepository.deleteById(id);
        log.info("Quiz supprimé : ID {}", id);
    }


    /**
     * Soumet une tentative de quiz
     */
//    public TentativeQuizResponseDTO soumettreQuiz(String userId, Long quizId, List<ReponseUtilisateurRequestDTO> reponsesDTO) {
//        log.debug("Soumission du quiz {} par l'utilisateur {}", quizId, userId);
//
//        Apprenat user = userRepository.findById(userId)
//                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé"));
//        Quiz quiz = getQuizById(quizId);
//
//        // Vérifier le nombre de tentatives
//        long nombreTentatives = tentativeQuizRepository.countByApprenantIdAndQuizId(userId, quizId);
//        if (nombreTentatives >= quiz.getNombreTentatives()) {
//            throw new BadRequestException("Nombre maximum de tentatives atteint pour ce quiz");
//        }
//
//        // Créer la tentative
//        TentativeQuiz tentative = new TentativeQuiz(user, quiz);
//        tentative = tentativeQuizRepository.save(tentative); // ⭐ Sauvegarder d'abord
//
//        // ⭐ Créer les réponses CORRECTEMENT
//        for (ReponseUtilisateurRequestDTO dto : reponsesDTO) {
//            // Récupérer la question
//            Question question = questionRepository.findById(dto.questionId())
//                    .orElseThrow(() -> new ResourceNotFoundException("Question non trouvée : " + dto.questionId()));
//
//            // Créer la réponse utilisateur
//            ReponseUtilisateur reponse = new ReponseUtilisateur();
//
//            reponse.setQuestion(question);  // ⭐ IMPORTANT : Lier la question
//
//            // Définir la réponse selon le type
//            if (dto.reponseOptionId() != null) {
//                reponse.setReponseOptionId(dto.reponseOptionId());
//            } else if (dto.reponseTexte() != null) {
//                reponse.setReponseTexte(dto.reponseTexte());
//            }
//
//            // Maintenant on peut valider (question n'est plus null)
//            reponse.validerReponse();
//
//            // Ajouter à la tentative
//            tentative.ajouterReponse(reponse);
//        }
//
//        // Calculer le score
//        tentative.calculerScore();
//        tentative = tentativeQuizRepository.save(tentative);
//
//        // Si réussi, mettre à jour la progression du module
//        if (tentative.isReussi()) {
//            updateModuleProgressionAfterQuiz(quiz.getModule().getId(), userId, tentative.getScore());
//        }
//
//        log.info("✅ Quiz soumis : Score {}, Réussi : {}", tentative.getScore(), tentative.isReussi());
//
//        return tentativeQuizMapper.toResponse(tentative);
//    }

    @Transactional
    public TentativeQuizResponseDTO soumettreQuiz(String userId, Long quizId, List<ReponseUtilisateurRequestDTO> reponsesDTO) {
        Apprenat user = userRepository.findById(userId).orElseThrow(()-> new EntityNotFoundException("Utilisateur introuvable"));
        Quiz quiz = getQuizById(quizId);

        // 1. Création de l'objet sans sauvegarde immédiate
        TentativeQuiz tentative = new TentativeQuiz(user, quiz);

        for (ReponseUtilisateurRequestDTO dto : reponsesDTO) {
            Question question = questionRepository.findById(dto.questionId()).orElseThrow(()-> new EntityNotFoundException("Question introuvable"));

            ReponseUtilisateur reponse = new ReponseUtilisateur();
            reponse.setQuestion(question);

            if (dto.reponseOptionId() != null) {
                reponse.setReponseOptionId(dto.reponseOptionId());
            } else if (dto.reponseTexte() != null) {
                reponse.setReponseTexte(dto.reponseTexte());
            }

            reponse.validerReponse();

            // 2. ajouterReponse s'occupe de mettre reponse.setTentativeQuiz(tentative)
            tentative.ajouterReponse(reponse);
        }

        tentative.calculerScore();

        // 3. Une seule sauvegarde (CascadeType.ALL s'occupera des réponses)
        tentative = tentativeQuizRepository.save(tentative);

        if (tentative.isReussi()) {
            updateModuleProgressionAfterQuiz(quiz.getModule().getId(), userId, tentative.getScore());
        }

        return tentativeQuizMapper.toResponse(tentative);
    }


    /**
     * Met à jour la progression du module après un quiz réussi
     */
    private void updateModuleProgressionAfterQuiz(Long moduleId, String userId, int score) {
        log.debug("Mise à jour de la progression après quiz : Module {}, User {}, Score {}",
                moduleId, userId, score);

        // ⭐ Trouver directement le ProgressionModule avec une requête optimisée
        ProgressionModule pm = progressionModuleRepository
                .findByUserIdAndModuleId(userId, moduleId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Aucune progression module trouvée pour l'utilisateur " + userId +
                                " et le module " + moduleId
                ));

        // Mettre à jour le score et marquer comme complet
        pm.setScoreQuiz(score);
        pm.setComplete(true);
        pm.setDateFin(LocalDateTime.now());

        // ⭐ Recalculer la progression du module avec COUNT
        Long totalCours = progressionCoursRepository.countByProgressionModuleId(pm.getId());
        Long coursVus = progressionCoursRepository.countByProgressionModuleIdAndVuTrue(pm.getId());

        if (totalCours > 0) {
            int progressionCours = (int) ((coursVus * 80) / totalCours);
            int progressionQuiz = (pm.getScoreQuiz() != null && pm.getComplete()) ? 20 : 0;
            pm.setProgression(Math.min(100, progressionCours + progressionQuiz));
        }

        pm = progressionModuleRepository.save(pm);

        log.info("✅ Module progression mis à jour : {}%, Score quiz: {}",
                pm.getProgression(), score);

        // ⭐ Mettre à jour la progression de la formation
        mettreAJourProgressionFormationAvecMoyenne(pm.getProgressionFormation().getId());
    }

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
            try {
                certificatService.genererCertificat(pf.getApprenant().getId(), pf.getFormation().getId());
                log.info("📜 Certificat auto-généré pour l'utilisateur {}", pf.getApprenant().getId());
            } catch (Exception e) {
                log.error("Erreur lors de la génération auto du certificat: {}", e.getMessage());
                // On ne bloque pas la transaction si le certificat échoue
            }
        }

        progressionFormationRepository.save(pf);
    }

    /**
     * Récupère les tentatives d'un utilisateur pour un quiz
     */
    @Transactional(readOnly = true)
    public List<TentativeQuiz> getTentatives(String userId, Long quizId) {
        log.debug("Récupération des tentatives de l'utilisateur {} pour le quiz {}", userId, quizId);
        return tentativeQuizRepository.findByApprenantIdAndQuizId(userId, quizId);
    }

    /**
     * Récupère la meilleure tentative
     */
    @Transactional(readOnly = true)
    public TentativeQuiz getMeilleureTentative(String userId, Long quizId) {
        log.debug("Récupération de la meilleure tentative pour le quiz {}", quizId);
        return tentativeQuizRepository.findBestAttempt(userId, quizId)
                .orElseThrow(() -> new ResourceNotFoundException("Aucune tentative trouvée"));
    }

    /**
     * Récupère la dernière tentative
     */
    @Transactional(readOnly = true)
    public TentativeQuiz getDerniereTentative(String userId, Long quizId) {
        log.debug("Récupération de la dernière tentative pour le quiz {}", quizId);
        return tentativeQuizRepository.findLastAttempt(userId, quizId)
                .orElseThrow(() -> new ResourceNotFoundException("Aucune tentative trouvée"));
    }

    /**
     * Vérifie si l'utilisateur a déjà réussi le quiz
     */
    @Transactional(readOnly = true)
    public boolean hasPassedQuiz(String userId, Long quizId) {
        return tentativeQuizRepository.existsByApprenantIdAndQuizIdAndReussiTrue(userId, quizId);
    }

    /**
     * Compte le nombre de tentatives restantes
     */
    @Transactional(readOnly = true)
    public int getTentativesRestantes(String userId, Long quizId) {
        Quiz quiz = getQuizById(quizId);
        long tentativesEffectuees = tentativeQuizRepository.countByApprenantIdAndQuizId(userId, quizId);
        return Math.max(0, quiz.getNombreTentatives() - (int) tentativesEffectuees);
    }

    /**
     * Récupère les statistiques d'un quiz
     */
    @Transactional(readOnly = true)
    public Object[] getQuizStatistics(Long quizId) {
        log.debug("Récupération des statistiques du quiz {}", quizId);
        return tentativeQuizRepository.getQuizStatistics(quizId);
    }
}

