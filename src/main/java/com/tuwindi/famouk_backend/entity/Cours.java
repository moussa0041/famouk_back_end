package com.tuwindi.famouk_backend.entity;

import com.tuwindi.famouk_backend.entity.enums.TypeContenu;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "cours")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Cours {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String titre;

    @Column(columnDefinition = "TEXT")
    private String contenu;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TypeContenu typeContenu;

    @Column(length = 500)
    private String videoUrl;

    @Column(length = 500)
    private String documentUrl;

    @Column(nullable = false)
    private Integer ordre;

    // Relations
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "module_id", nullable = false)
    private Module module;

    @OneToMany(mappedBy = "cours", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ProgressionCours> progressionsCours = new HashSet<>();

    // Constructeur utilitaire
    public Cours(String titre, String contenu, TypeContenu typeContenu, Integer ordre) {
        this.titre = titre;
        this.contenu = contenu;
        this.typeContenu = typeContenu;
        this.ordre = ordre;
    }

    // Méthodes utilitaires
    public boolean isVideo() {
        return typeContenu == TypeContenu.VIDEO;
    }

    public boolean isTexte() {
        return typeContenu == TypeContenu.TEXTE;
    }

    public boolean isPdf() {
        return typeContenu == TypeContenu.PDF;
    }

    public boolean isPresentation() {
        return typeContenu == TypeContenu.PRESENTATION;
    }

    public boolean hasVideo() {
        return videoUrl != null && !videoUrl.isEmpty();
    }

    public boolean hasDocument() {
        return documentUrl != null && !documentUrl.isEmpty();
    }
}
