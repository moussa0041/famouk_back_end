package com.tuwindi.famouk_backend.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "tentative_quiz")
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class TentativeQuiz {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime dateTentative;

    @Column(nullable = false)
    private Integer score = 0; // pourcentage 0-100

    @Column(nullable = false)
    private Integer tempsPassé = 0; // en secondes

    @Column(nullable = false)
    private Boolean reussi = false;

    // Relations
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "apprenant_id", nullable = false)
    private Apprenat apprenant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "quiz_id", nullable = false)
    private Quiz quiz;

    @OneToMany(mappedBy = "tentativeQuiz", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ReponseUtilisateur> reponsesUtilisateurs = new HashSet<>();

    // Constructeur utilitaire
    public TentativeQuiz(Apprenat user, Quiz quiz) {
        this.apprenant = user;
        this.quiz = quiz;
        this.score = 0;
        this.tempsPassé = 0;
        this.reussi = false;
    }

    // Méthodes utilitaires
    public void calculerScore() {
        if (reponsesUtilisateurs.isEmpty()) {
            this.score = 0;
            this.reussi = false;
            return;
        }

        // Calculer les points obtenus
        int pointsObtenus = reponsesUtilisateurs.stream()
                .filter(ReponseUtilisateur::getEstCorrecte)
                .mapToInt(ru -> ru.getQuestion().getPoints())
                .sum();

        // Calculer les points totaux
        int pointsTotal = quiz.getPointsTotal();

        // Calculer le pourcentage
        if (pointsTotal > 0) {
            this.score = (pointsObtenus * 100) / pointsTotal;
        } else {
            this.score = 0;
        }

        // Vérifier si le score minimum est atteint
        this.reussi = this.score >= quiz.getScoreMinimum();
    }

    public void ajouterReponse(ReponseUtilisateur reponse) {
        reponsesUtilisateurs.add(reponse);
        reponse.setTentativeQuiz(this);
    }

    public int getNombreReponsesCorrectes() {
        return (int) reponsesUtilisateurs.stream()
                .filter(ReponseUtilisateur::getEstCorrecte)
                .count();
    }

    public int getNombreReponses() {
        return reponsesUtilisateurs.size();
    }

    public int getTempsEnMinutes() {
        return tempsPassé / 60;
    }

    public boolean isReussi() {
        return reussi;
    }
}
