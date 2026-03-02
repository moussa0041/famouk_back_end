package com.tuwindi.famouk_backend.repository;


import com.tuwindi.famouk_backend.entity.Module;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ModuleRepository extends JpaRepository<Module, Long> {

    /**
     * Recherche les modules d'une formation, ordonnés par ordre
     */
    List<Module> findByFormationIdOrderByOrdreAsc(Long formationId);

    /**
     * Compte le nombre de modules dans une formation
     */
    long countByFormationId(Long formationId);

    /**
     * Recherche un module par formation et ordre
     */
    @Query("SELECT m FROM Module m WHERE m.formation.id = :formationId AND m.ordre = :ordre")
    Module findByFormationIdAndOrdre(@Param("formationId") Long formationId, @Param("ordre") Integer ordre);
}
