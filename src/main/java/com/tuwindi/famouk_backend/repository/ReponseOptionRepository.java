package com.tuwindi.famouk_backend.repository;


import com.tuwindi.famouk_backend.entity.ReponseOption;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReponseOptionRepository extends JpaRepository<ReponseOption, Long> {

    /**
     * Recherche les options de réponse d'une question
     */
    List<ReponseOption> findByQuestionId(Long questionId);

    /**
     * Recherche les réponses correctes d'une question
     */
    List<ReponseOption> findByQuestionIdAndEstCorrecteTrue(Long questionId);

    /**
     * Compte le nombre de réponses d'une question
     */
    long countByQuestionId(Long questionId);
}
