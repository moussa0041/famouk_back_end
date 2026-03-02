package com.tuwindi.famouk_backend.repository;


import com.tuwindi.famouk_backend.entity.ProgressionModule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProgressionModuleRepository extends JpaRepository<ProgressionModule, Long> {

    /**
     * Recherche les progressions modules d'une progression formation
     */
    List<ProgressionModule> findByProgressionFormationId(Long progressionFormationId);

    /**
     * Recherche une progression module spécifique
     */
    Optional<ProgressionModule> findByProgressionFormationIdAndModuleId(
            Long progressionFormationId, Long moduleId);

    /**
     * Compte les modules complétés d'une progression formation
     */
    long countByProgressionFormationIdAndCompleteTrue(Long progressionFormationId);

    /**
     * Compte le nombre total de modules d'une progression formation
     */
    long countByProgressionFormationId(Long progressionFormationId);

    /**
     * Vérifie si tous les modules sont complétés
     */
    @Query("SELECT CASE WHEN COUNT(pm) = COUNT(CASE WHEN pm.complete = true THEN 1 END) " +
           "THEN true ELSE false END FROM ProgressionModule pm " +
           "WHERE pm.progressionFormation.id = :progressionFormationId")
    boolean areAllModulesCompleted(@Param("progressionFormationId") Long progressionFormationId);

    /**
     * Recherche les modules non complétés
     */
    List<ProgressionModule> findByProgressionFormationIdAndCompleteFalse(Long progressionFormationId);

    /**
     * Recherche le prochain module non complété
     */
    @Query("SELECT pm FROM ProgressionModule pm " +
           "WHERE pm.progressionFormation.id = :progressionFormationId " +
           "AND pm.complete = false " +
           "ORDER BY pm.module.ordre ASC")
    Optional<ProgressionModule> findNextIncompleteModule(@Param("progressionFormationId") Long progressionFormationId);

    // Calculer la moyenne directement en SQL
    @Query("SELECT AVG(pm.progression) FROM ProgressionModule pm " +
            "WHERE pm.progressionFormation.id = :progressionFormationId")
    Double calculateAverageProgression(@Param("progressionFormationId") Long progressionFormationId);

    @Query("SELECT pm FROM ProgressionModule pm " +
            "JOIN pm.progressionFormation pf " +
            "WHERE pf.apprenant.id = :userId AND pm.module.id = :moduleId")
    Optional<ProgressionModule> findByUserIdAndModuleId(
            @Param("userId") String userId,
            @Param("moduleId") Long moduleId
    );
}
