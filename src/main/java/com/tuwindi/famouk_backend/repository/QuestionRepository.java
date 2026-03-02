package com.tuwindi.famouk_backend.repository;


import com.tuwindi.famouk_backend.entity.Question;
import com.tuwindi.famouk_backend.entity.enums.TypeQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Long> {

    /**
     * Recherche les questions d'un quiz
     */
    List<Question> findByQuizId(Long quizId);

    /**
     * Recherche les questions par type
     */
    List<Question> findByType(TypeQuestion type);

    /**
     * Compte le nombre de questions dans un quiz
     */
    long countByQuizId(Long quizId);

    /**
     * Recherche les questions d'un quiz par type
     */
    List<Question> findByQuizIdAndType(Long quizId, TypeQuestion type);
}
