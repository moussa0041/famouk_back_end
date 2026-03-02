package com.tuwindi.famouk_backend.entity;

import com.tuwindi.famouk_backend.entity.enums.Niveau;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "formations")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Formation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String titre;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(length = 500)
    private String imageUrl;

    @Column(length = 50)
    private String categorie;

    @Column(nullable = false)
    private Integer dureeEstimee; // en minutes

    @Column(length = 20)
    @Enumerated(EnumType.STRING)
    private Niveau niveau;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime dateCreation;

    @Column(nullable = false)
    private Boolean active = true;

    // Relations
    @OneToMany(mappedBy = "formation", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("ordre ASC")
    private List<Module> modules = new ArrayList<>();

    @OneToMany(mappedBy = "formation", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ProgressionFormation> progressionsFormations = new HashSet<>();

    @OneToMany(mappedBy = "formation", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Certificat> certificats = new HashSet<>();

    // Constructeur utilitaire
    public Formation(String titre, String description, String categorie, Integer dureeEstimee, Niveau niveau) {
        this.titre = titre;
        this.description = description;
        this.categorie = categorie;
        this.dureeEstimee = dureeEstimee;
        this.niveau = niveau;
        this.active = true;
    }

    // Méthodes utilitaires
    public void ajouterModule(Module module) {
        modules.add(module);
        module.setFormation(this);
    }

    public void supprimerModule(Module module) {
        modules.remove(module);
        module.setFormation(null);
    }

    public int getNombreModules() {
        return modules.size();
    }

    public boolean isDebutant() {
        return Niveau.DEBUTANT.equals(niveau);
    }

    public boolean isIntermediaire() {
        return Niveau.Intermediaire.equals(niveau);
    }

    public boolean isAvance() {
        return Niveau.AVANCER.equals(niveau);
    }
}
