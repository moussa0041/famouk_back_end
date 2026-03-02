package com.tuwindi.famouk_backend.repository;


import com.tuwindi.famouk_backend.entity.ReponseUtilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReponseUtilisateurRepository extends JpaRepository<ReponseUtilisateur, Long> {

    /**
     * Recherche les réponses d'une tentative de quiz
     */
    List<ReponseUtilisateur> findByTentativeQuizId(Long tentativeQuizId);

    /**
     * Recherche une réponse spécifique (tentative + question)
     */
    Optional<ReponseUtilisateur> findByTentativeQuizIdAndQuestionId(
            Long tentativeQuizId, Long questionId);

    /**
     * Compte les réponses correctes d'une tentative
     */
    long countByTentativeQuizIdAndEstCorrecteTrue(Long tentativeQuizId);

    /**
     * Compte le nombre total de réponses d'une tentative
     */
    long countByTentativeQuizId(Long tentativeQuizId);

    /**
     * Recherche toutes les réponses à une question
     */
    List<ReponseUtilisateur> findByQuestionId(Long questionId);

    /**
     * Compte les réponses correctes à une question
     */
    long countByQuestionIdAndEstCorrecteTrue(Long questionId);
}
