package com.tuwindi.famouk_backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.tuwindi.famouk_backend.entity.enums.StatutProgression;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "progression_formations", 
       uniqueConstraints = @UniqueConstraint(columnNames = {"apprenant_id", "formation_id"}))
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ProgressionFormation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime dateDebut;

    @Column
    private LocalDateTime dateFin;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutProgression statut = StatutProgression.EN_COURS;

    @Column(nullable = false)
    private Integer progression = 0; // pourcentage 0-100

    @Column(nullable = false)
    private Integer tempsTotal = 0; // en minutes

    // Relations
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "apprenant_id", nullable = false)
    @JsonIgnoreProperties({"progressionsFormations", "tentativesQuiz", "certificats"})
    private Apprenat apprenant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "formation_id", nullable = false)
    @JsonIgnoreProperties({"modules", "progressionsFormations", "certificats"})
    private Formation formation;

    @OneToMany(mappedBy = "progressionFormation", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnoreProperties({"progressionFormation"})
    private Set<ProgressionModule> progressionsModules = new HashSet<>();

    @OneToOne(mappedBy = "progressionFormation", cascade = CascadeType.ALL, orphanRemoval = true)
    private Certificat certificat;

    // Constructeur utilitaire
    public ProgressionFormation(Apprenat apprenant, Formation formation) {
        this.apprenant = apprenant;
        this.formation = formation;
        this.statut = StatutProgression.EN_COURS;
        this.progression = 0;
        this.tempsTotal = 0;
    }

    // Méthodes utilitaires
    public void demarrer() {
        this.dateDebut = LocalDateTime.now();
        this.statut = StatutProgression.EN_COURS;
    }

    public void terminer() {
        this.dateFin = LocalDateTime.now();
        this.statut = StatutProgression.TERMINE;
        this.progression = 100;
    }

    public void mettreAJourProgression() {
        if (progressionsModules == null || progressionsModules.isEmpty()) {
            this.progression = 0;
            return;
        }

        // ✅ Utiliser stream()
        long modulesComplets = progressionsModules.stream()
                .filter(ProgressionModule::getComplete)
                .count();

        this.progression = (int) ((modulesComplets * 100) / progressionsModules.size());

        if (this.progression == 100 && this.statut == StatutProgression.EN_COURS) {
            terminer();
        }
    }

    public void ajouterTemps(int minutes) {
        this.tempsTotal += minutes;
    }

    public boolean isTermine() {
        return statut == StatutProgression.TERMINE;
    }

    public boolean isEnCours() {
        return statut == StatutProgression.EN_COURS;
    }

    public boolean isNonCommence() {
        return statut == StatutProgression.NON_COMMENCE;
    }

    public int getProgressionPourcentage() {
        return progression;
    }
}
