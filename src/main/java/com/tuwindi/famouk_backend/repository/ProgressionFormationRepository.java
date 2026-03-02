package com.tuwindi.famouk_backend.repository;


import com.tuwindi.famouk_backend.entity.ProgressionFormation;
import com.tuwindi.famouk_backend.entity.enums.StatutProgression;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProgressionFormationRepository extends JpaRepository<ProgressionFormation, Long> {

    /**
     * Recherche toutes les progressions d'un utilisateur
     */
    List<ProgressionFormation> findByApprenantId(String userId);

    /**
     * Recherche les progressions d'un utilisateur par statut
     */
    List<ProgressionFormation> findByApprenantIdAndStatut(String userId, StatutProgression statut);

    /**
     * Recherche toutes les progressions d'une formation
     */
    List<ProgressionFormation> findByFormationId(Long formationId);

    /**
     * Recherche une progression spécifique (utilisateur + formation)
     */
    Optional<ProgressionFormation> findByApprenantIdAndFormationId(String userId, Long formationId);

    /**
     * Vérifie si un utilisateur a déjà une progression pour une formation
     */
    boolean existsByApprenantIdAndFormationId(String userId, Long formationId);

    /**
     * Compte les progressions terminées d'un utilisateur
     */
    long countByApprenantIdAndStatut(String userId, StatutProgression statut);

    /**
     * Recherche les formations en cours d'un utilisateur
     */
    @Query("SELECT pf FROM ProgressionFormation pf " +
           "WHERE pf.apprenant.id = :userId AND pf.statut = 'EN_COURS' " +
           "ORDER BY pf.dateDebut DESC")
    List<ProgressionFormation> findFormationsEnCours(@Param("userId") String userId);

    /**
     * Recherche les formations terminées d'un utilisateur
     */
    @Query("SELECT pf FROM ProgressionFormation pf " +
           "WHERE pf.apprenant.id = :userId AND pf.statut = 'TERMINE' " +
           "ORDER BY pf.dateFin DESC")
    List<ProgressionFormation> findFormationsTerminees(@Param("userId") String userId);

    /**
     * Calcule le temps total passé par un utilisateur
     */
    @Query("SELECT SUM(pf.tempsTotal) FROM ProgressionFormation pf WHERE pf.apprenant.id = :userId")
    Integer calculateTotalTimeByApprenant(@Param("userId") String userId);

    /**
     * Calcule la progression moyenne d'un utilisateur
     */
    @Query("SELECT AVG(pf.progression) FROM ProgressionFormation pf " +
           "WHERE pf.apprenant.id = :userId AND pf.statut = 'EN_COURS'")
    Double calculateAverageProgressionByApprenant(@Param("userId") String userId);

    /**
     * Statistiques d'une formation
     */
    @Query("SELECT COUNT(pf), AVG(pf.progression) FROM ProgressionFormation pf " +
           "WHERE pf.formation.id = :formationId")
    Object[] getFormationStatistics(@Param("formationId") Long formationId);
}
