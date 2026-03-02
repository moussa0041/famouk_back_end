package com.tuwindi.famouk_backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;


import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "progression_modules")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProgressionModule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Boolean complete = false;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime dateDebut;

    @Column
    private LocalDateTime dateFin;

    @Column(nullable = false)
    private Integer progression = 0; // pourcentage 0-100

    @Column
    private Integer scoreQuiz;

    // Relations
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "progression_formation_id", nullable = false)
    @JsonIgnoreProperties({"progressionsModules", "apprenant", "formation"})
    private ProgressionFormation progressionFormation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "module_id", nullable = false)
    @JsonIgnoreProperties({"formation", "cours", "quiz", "progressionsModules"})
    private Module module;

    @OneToMany(mappedBy = "progressionModule", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnoreProperties({"progressionModule"})
    private Set<ProgressionCours> progressionsCours = new HashSet<>();

    // Constructeur utilitaire
    public ProgressionModule(ProgressionFormation progressionFormation, Module module) {
        this.progressionFormation = progressionFormation;
        this.module = module;
        this.complete = false;
        this.progression = 0;
    }

    // Méthodes utilitaires
    public void marquerComplete() {
        this.complete = true;
        this.dateFin = LocalDateTime.now();
        this.progression = 100;
    }

    public void calculerProgression() {
        if (progressionsCours == null || progressionsCours.isEmpty()) {
            this.progression = 0;
            return;
        }
        if (progressionsCours.isEmpty()) {
            this.progression = 0;
            return;
        }

        long coursVus = progressionsCours.stream()
                .filter(ProgressionCours::getVu)
                .count();

        // Progression basée sur les cours vus
        int progressionCours = (int) ((coursVus * 80) / progressionsCours.size());

        // Ajouter 20% si le quiz est réussi
        int progressionQuizComponent = (scoreQuiz != null && complete) ? 20 : 0;

        this.progression = Math.min(100, progressionCours + progressionQuizComponent);
    }

    public void setScoreQuiz(Integer score) {
        this.scoreQuiz = score;
        calculerProgression();
    }

    public boolean tousCoursVus() {
        return progressionsCours.stream()
                .allMatch(ProgressionCours::getVu);
    }

    public int getNombreCoursVus() {
        return (int) progressionsCours.stream()
                .filter(ProgressionCours::getVu)
                .count();
    }

    public int getNombreTotalCours() {
        return progressionsCours.size();
    }
}
