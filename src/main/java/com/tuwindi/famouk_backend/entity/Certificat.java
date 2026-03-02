package com.tuwindi.famouk_backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "certificats")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Certificat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String numCertificat;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime dateEmission;

    @Column(length = 500)
    private String urlPdf;

    @Column(nullable = false)
    private Boolean verifie = true;

    // Relations
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "apprenant_id", nullable = false)
    private Apprenat apprenant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "formation_id", nullable = false)
    private Formation formation;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "progression_formation_id")
    @JsonIgnore
    private ProgressionFormation progressionFormation;

    // Constructeur utilitaire
    public Certificat(Apprenat user, Formation formation, ProgressionFormation progressionFormation) {
        this.apprenant = user;
        this.formation = formation;
        this.progressionFormation = progressionFormation;
        this.numCertificat = genererNumeroCertificat();
        this.verifie = true;
    }

    // Méthodes utilitaires
    private String genererNumeroCertificat() {
        return "CERT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    public void setUrlPdf(String urlPdf) {
        this.urlPdf = urlPdf;
    }

    public boolean hasPdf() {
        return urlPdf != null && !urlPdf.isEmpty();
    }

    public String getNomCompletUtilisateur() {
        return apprenant.getNomComplet();
    }

    public String getTitreFormation() {
        return formation.getTitre();
    }

    public boolean isVerifie() {
        return verifie;
    }

    public void marquerCommeNonVerifie() {
        this.verifie = false;
    }

    public void marquerCommeVerifie() {
        this.verifie = true;
    }

    @PrePersist
    public void prePersist() {
        if (numCertificat == null || numCertificat.isEmpty()) {
            this.numCertificat = genererNumeroCertificat();
        }
    }
}
