package com.tuwindi.famouk_backend.repository;

import com.tuwindi.famouk_backend.entity.Formation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FormationRepository extends JpaRepository<Formation, Long> {

    /**
     * Recherche toutes les formations actives
     */
    List<Formation> findByActiveTrue();

    /**
     * Recherche les formations par catégorie
     */
    List<Formation> findByCategorie(String categorie);

    /**
     * Recherche les formations actives par catégorie
     */
    List<Formation> findByCategorieAndActiveTrue(String categorie);

    /**
     * Recherche les formations par niveau
     */
    List<Formation> findByNiveau(String niveau);

    /**
     * Recherche les formations actives par niveau
     */
    List<Formation> findByNiveauAndActiveTrue(String niveau);

    /**
     * Recherche les formations dont le titre contient le mot-clé
     */
    @Query("SELECT f FROM Formation f WHERE " +
           "LOWER(f.titre) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(f.description) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Formation> searchByKeyword(@Param("keyword") String keyword);

    /**
     * Recherche les formations actives par mot-clé
     */
    @Query("SELECT f FROM Formation f WHERE f.active = true AND (" +
           "LOWER(f.titre) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(f.description) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<Formation> searchActiveByKeyword(@Param("keyword") String keyword);

    /**
     * Recherche les formations avec durée inférieure ou égale
     */
    List<Formation> findByDureeEstimeeLessThanEqual(Integer duree);

    /**
     * Obtenir toutes les catégories distinctes
     */
    @Query("SELECT DISTINCT f.categorie FROM Formation f WHERE f.categorie IS NOT NULL ORDER BY f.categorie")
    List<String> findAllCategories();

    /**
     * Obtenir tous les niveaux distincts
     */
    @Query("SELECT DISTINCT f.niveau FROM Formation f WHERE f.niveau IS NOT NULL ORDER BY f.niveau")
    List<String> findAllNiveaux();

    /**
     * Compte le nombre de formations actives
     */
    long countByActiveTrue();

    /**
     * Formations les plus populaires (avec le plus de progressions)
     */
    @Query("SELECT f FROM Formation f " +
           "LEFT JOIN f.progressionsFormations pf " +
           "WHERE f.active = true " +
           "GROUP BY f.id " +
           "ORDER BY COUNT(pf) DESC")
    List<Formation> findMostPopular();

    /**
     * Formations les plus récentes
     */
    List<Formation> findTop10ByActiveTrueOrderByDateCreationDesc();

    /**
     * Recherche avancée avec filtres multiples
     */
    @Query("SELECT f FROM Formation f WHERE " +
           "(:categorie IS NULL OR f.categorie = :categorie) AND " +
           "(:niveau IS NULL OR f.niveau = :niveau) AND " +
           "(:maxDuree IS NULL OR f.dureeEstimee <= :maxDuree) AND " +
           "f.active = true")
    List<Formation> searchWithFilters(
            @Param("categorie") String categorie,
            @Param("niveau") String niveau,
            @Param("maxDuree") Integer maxDuree
    );
}
