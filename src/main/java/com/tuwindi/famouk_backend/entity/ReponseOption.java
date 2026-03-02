package com.tuwindi.famouk_backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "reponse_options")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReponseOption {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String texte;

    @Column(nullable = false)
    private Boolean estCorrecte = false;

    // Relations
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;

    // Constructeur utilitaire
    public ReponseOption(String texte, Boolean estCorrecte) {
        this.texte = texte;
        this.estCorrecte = estCorrecte;
    }
}
