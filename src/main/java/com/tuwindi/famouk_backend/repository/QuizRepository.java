package com.tuwindi.famouk_backend.repository;


import com.tuwindi.famouk_backend.entity.Quiz;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface QuizRepository extends JpaRepository<Quiz, Long> {

    /**
     * Recherche le quiz d'un module
     */
    Optional<Quiz> findByModuleId(Long moduleId);

    /**
     * Vérifie si un module a un quiz
     */
    boolean existsByModuleId(Long moduleId);
}
