package com.tuwindi.famouk_backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "reponse_utilisateurs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ReponseUtilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(columnDefinition = "TEXT")
    private String reponseTexte; // Pour les questions à réponse courte

    @Column
    private Long reponseOptionId; // Pour les QCM et Vrai/Faux

    @Column(nullable = false)
    private Boolean estCorrecte = false;

    // Relations
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tentative_quiz_id", nullable = false)
    @JsonIgnore
    private TentativeQuiz tentativeQuiz;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;

    // Constructeur utilitaire pour QCM/Vrai-Faux
    public ReponseUtilisateur(TentativeQuiz tentativeQuiz, Question question, Long reponseOptionId) {
        this.tentativeQuiz = tentativeQuiz;
        this.question = question;
        this.reponseOptionId = reponseOptionId;
        validerReponse();
    }

    // Constructeur utilitaire pour réponse courte
    public ReponseUtilisateur(TentativeQuiz tentativeQuiz, Question question, String reponseTexte) {
        this.tentativeQuiz = tentativeQuiz;
        this.question = question;
        this.reponseTexte = reponseTexte;
        this.estCorrecte = false; // À corriger manuellement pour les réponses courtes
    }

    // Méthodes utilitaires
    public void validerReponse() {
        if (question.isReponseCourte()) {
            // Les réponses courtes doivent être corrigées manuellement
            this.estCorrecte = false;
            return;
        }

        if (reponseOptionId == null) {
            this.estCorrecte = false;
            return;
        }

        // Vérifier si l'option de réponse sélectionnée est correcte
        this.estCorrecte = question.getReponseOptions().stream()
                .anyMatch(option -> option.getId().equals(reponseOptionId) && option.getEstCorrecte());
    }

    public boolean isQcm() {
        return question.isQcm();
    }

    public boolean isVraiFaux() {
        return question.isVraiFaux();
    }

    public boolean isReponseCourte() {
        return question.isReponseCourte();
    }
}
