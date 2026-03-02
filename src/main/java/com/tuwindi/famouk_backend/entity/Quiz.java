package com.tuwindi.famouk_backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "quiz")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Quiz {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String titre;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private Integer duree; // en minutes

    @Column(nullable = false)
    private Integer scoreMinimum; // pourcentage requis pour réussir (0-100)

    @Column(nullable = false)
    private Integer nombreTentatives; // nombre de tentatives autorisées

    // Relations
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "module_id", nullable = false)
    private Module module;

    @OneToMany(mappedBy = "quiz", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<Question> questions = new ArrayList<>();

    @OneToMany(mappedBy = "quiz", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<TentativeQuiz> tentatives = new HashSet<>();

    // Constructeur utilitaire
    public Quiz(String titre, String description, Integer duree, Integer scoreMinimum, Integer nombreTentatives) {
        this.titre = titre;
        this.description = description;
        this.duree = duree;
        this.scoreMinimum = scoreMinimum;
        this.nombreTentatives = nombreTentatives;
    }

    // Méthodes utilitaires
    public void ajouterQuestion(Question question) {
        questions.add(question);
        question.setQuiz(this);
    }

    public void supprimerQuestion(Question question) {
        questions.remove(question);
        question.setQuiz(null);
    }

    public int getNombreQuestions() {
        return questions.size();
    }

    public int getPointsTotal() {
        return questions.stream()
                .mapToInt(Question::getPoints)
                .sum();
    }

    public boolean isScoreReussi(int score) {
        return score >= scoreMinimum;
    }
}
