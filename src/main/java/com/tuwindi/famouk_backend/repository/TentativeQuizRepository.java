package com.tuwindi.famouk_backend.repository;


import com.tuwindi.famouk_backend.entity.TentativeQuiz;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TentativeQuizRepository extends JpaRepository<TentativeQuiz, Long> {

    /**
     * Recherche toutes les tentatives d'un utilisateur
     */
    List<TentativeQuiz> findByApprenantId(String userId);

    /**
     * Recherche les tentatives d'un utilisateur pour un quiz spécifique
     */
    List<TentativeQuiz> findByApprenantIdAndQuizId(String userId, Long quizId);

    /**
     * Recherche les tentatives réussies d'un utilisateur
     */
    List<TentativeQuiz> findByApprenantIdAndReussiTrue(String userId);

    /**
     * Compte le nombre de tentatives d'un utilisateur pour un quiz
     */
    long countByApprenantIdAndQuizId(String userId, Long quizId);

    /**
     * Compte le nombre de tentatives réussies
     */
    long countByApprenantIdAndQuizIdAndReussiTrue(String userId, Long quizId);

    /**
     * Recherche la meilleure tentative d'un utilisateur pour un quiz
     */
    @Query("SELECT t FROM TentativeQuiz t " +
           "WHERE t.apprenant.id = :userId AND t.quiz.id = :quizId " +
           "ORDER BY t.score DESC, t.dateTentative DESC")
    Optional<TentativeQuiz> findBestAttempt(@Param("userId") String userId, @Param("quizId") Long quizId);

    /**
     * Recherche la dernière tentative d'un utilisateur pour un quiz
     */
    @Query("SELECT t FROM TentativeQuiz t " +
           "WHERE t.apprenant.id = :userId AND t.quiz.id = :quizId " +
           "ORDER BY t.dateTentative DESC")
    Optional<TentativeQuiz> findLastAttempt(@Param("userId") String userId, @Param("quizId") Long quizId);

    /**
     * Vérifie si l'utilisateur a déjà réussi le quiz
     */
    boolean existsByApprenantIdAndQuizIdAndReussiTrue(String userId, Long quizId);

    /**
     * Calcule la moyenne des scores d'un utilisateur
     */
    @Query("SELECT AVG(t.score) FROM TentativeQuiz t WHERE t.apprenant.id = :userId")
    Double calculateAverageScoreByApprenant(@Param("userId") String userId);

    /**
     * Statistiques d'un quiz
     */
    @Query("SELECT COUNT(t), AVG(t.score), " +
           "COUNT(CASE WHEN t.reussi = true THEN 1 END) * 100.0 / COUNT(t) " +
           "FROM TentativeQuiz t WHERE t.quiz.id = :quizId")
    Object[] getQuizStatistics(@Param("quizId") Long quizId);
}
