package com.tuwindi.famouk_backend.repository;


import com.tuwindi.famouk_backend.entity.ProgressionCours;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProgressionCoursRepository extends JpaRepository<ProgressionCours, Long> {

    /**
     * Recherche les progressions cours d'une progression module
     */
    List<ProgressionCours> findByProgressionModuleId(Long progressionModuleId);

    /**
     * Recherche une progression cours spécifique
     */
    Optional<ProgressionCours> findByProgressionModuleIdAndCoursId(
            Long progressionModuleId, Long coursId);

    /**
     * Compte les cours vus d'une progression module
     */
    long countByProgressionModuleIdAndVuTrue(Long progressionModuleId);

    /**
     * Compte le nombre total de cours d'une progression module
     */
    long countByProgressionModuleId(Long progressionModuleId);

    /**
     * Vérifie si tous les cours sont vus
     */
    @Query("SELECT CASE WHEN COUNT(pc) = COUNT(CASE WHEN pc.vu = true THEN 1 END) " +
           "THEN true ELSE false END FROM ProgressionCours pc " +
           "WHERE pc.progressionModule.id = :progressionModuleId")
    boolean areAllCoursViewed(@Param("progressionModuleId") Long progressionModuleId);

    /**
     * Recherche les cours non vus
     */
    List<ProgressionCours> findByProgressionModuleIdAndVuFalse(Long progressionModuleId);

    /**
     * Recherche le prochain cours non vu
     */
    @Query("SELECT pc FROM ProgressionCours pc " +
           "WHERE pc.progressionModule.id = :progressionModuleId " +
           "AND pc.vu = false " +
           "ORDER BY pc.cours.ordre ASC")
    Optional<ProgressionCours> findNextUnviewedCours(@Param("progressionModuleId") Long progressionModuleId);

    /**
     * Calcule le temps total passé sur un module
     */
    @Query("SELECT SUM(pc.tempsPasse) FROM ProgressionCours pc " +
           "WHERE pc.progressionModule.id = :progressionModuleId")
    Integer calculateTotalTimeByModule(@Param("progressionModuleId") Long progressionModuleId);


    /**
     * Trouve la progression cours d'un utilisateur pour un cours spécifique
     * En passant par les relations : ProgressionCours -> ProgressionModule -> ProgressionFormation -> Apprenant
     */
    @Query("SELECT pc FROM ProgressionCours pc " +
            "JOIN pc.progressionModule pm " +
            "JOIN pm.progressionFormation pf " +
            "WHERE pf.apprenant.id = :userId AND pc.cours.id = :coursId")
    Optional<ProgressionCours> findByUserIdAndCoursId(
            @Param("userId") String userId,
            @Param("coursId") Long coursId
    );
}
