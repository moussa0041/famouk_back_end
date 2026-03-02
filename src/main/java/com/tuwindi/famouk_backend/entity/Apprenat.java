package com.tuwindi.famouk_backend.entity;

import com.tuwindi.famouk_backend.entity.enums.Role;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Setter
@Getter
@Table(name = "apprenants")
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class Apprenat extends Utilisateur{

    // Relations
    @OneToMany(mappedBy = "apprenant", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ProgressionFormation> progressionsFormations = new HashSet<>();

    @OneToMany(mappedBy = "apprenant", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<TentativeQuiz> tentativesQuiz = new HashSet<>();

    @OneToMany(mappedBy = "apprenant", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Certificat> certificats = new HashSet<>();

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime dateInscription;

    // Méthodes utilitaires
//    public String getNomComplet() {
//        return prenom + " " + nom;
//    }
    @Transient // Hibernate ignorera ce champ lors de la création des tables
    public String getNomComplet() {
        return (getPrenom() != null ? getPrenom() : "") + " " + (getNom() != null ? getNom() : "");
    }
}
