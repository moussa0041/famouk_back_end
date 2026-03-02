package com.tuwindi.famouk_backend.repository;

import com.tuwindi.famouk_backend.entity.Cours;
import com.tuwindi.famouk_backend.entity.enums.TypeContenu;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CoursRepository extends JpaRepository<Cours, Long> {

    /**
     * Recherche les cours d'un module, ordonnés par ordre
     */
    List<Cours> findByModuleIdOrderByOrdreAsc(Long moduleId);

    /**
     * Recherche les cours par type de contenu
     */
    List<Cours> findByTypeContenu(TypeContenu typeContenu);

    /**
     * Compte le nombre de cours dans un module
     */
    long countByModuleId(Long moduleId);

    /**
     * Recherche les cours d'un module par type de contenu
     */
    List<Cours> findByModuleIdAndTypeContenu(Long moduleId, TypeContenu typeContenu);
}
