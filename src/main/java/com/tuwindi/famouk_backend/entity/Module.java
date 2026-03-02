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
@Table(name = "modules")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Module {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String titre;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private Integer ordre;

    @Column(nullable = false)
    private Integer dureeEstimee; // en minutes

    // Relations
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "formation_id", nullable = false)
    private Formation formation;

    @OneToMany(mappedBy = "module", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("ordre ASC")
    private List<Cours> cours = new ArrayList<>();

    @OneToOne(mappedBy = "module", cascade = CascadeType.ALL, orphanRemoval = true)
    private Quiz quiz;

    @OneToMany(mappedBy = "module", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ProgressionModule> progressionsModules = new HashSet<>();

    // Constructeur utilitaire
    public Module(String titre, String description, Integer ordre, Integer dureeEstimee) {
        this.titre = titre;
        this.description = description;
        this.ordre = ordre;
        this.dureeEstimee = dureeEstimee;
    }

    // Méthodes utilitaires
    public void ajouterCours(Cours coursItem) {
        cours.add(coursItem);
        coursItem.setModule(this);
    }

    public void supprimerCours(Cours coursItem) {
        cours.remove(coursItem);
        coursItem.setModule(null);
    }

    public void setQuiz(Quiz quizItem) {
        this.quiz = quizItem;
        if (quizItem != null) {
            quizItem.setModule(this);
        }
    }

    public int getNombreCours() {
        return cours.size();
    }

    public boolean hasQuiz() {
        return quiz != null;
    }
}
