package com.tuwindi.famouk_backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "progression_cours")
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ProgressionCours {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Boolean vu = false;

    @Column
    private LocalDateTime dateVu;

    @Column(nullable = false)
    private Integer tempsPasse = 0; // en secondes

    // Relations
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "progression_module_id", nullable = false)
    @JsonIgnoreProperties({"progressionsCours", "progressionFormation"})
    private ProgressionModule progressionModule;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cours_id", nullable = false)
    @JsonIgnoreProperties({"module", "progressionsCours"})
    private Cours cours;

    // Constructeur utilitaire
    public ProgressionCours(ProgressionModule progressionModule, Cours cours) {
        this.progressionModule = progressionModule;
        this.cours = cours;
        this.vu = false;
        this.tempsPasse = 0;
    }

    // Méthodes utilitaires
    public void marquerVu() {
        if (!this.vu) {
            this.vu = true;
            this.dateVu = LocalDateTime.now();
        }
    }

    public void ajouterTemps(int secondes) {
        this.tempsPasse += secondes;
    }

    public int getTempsEnMinutes() {
        return tempsPasse / 60;
    }

    public boolean isVuRecemment() {
        if (dateVu == null) return false;
        return dateVu.isAfter(LocalDateTime.now().minusDays(7));
    }
}
