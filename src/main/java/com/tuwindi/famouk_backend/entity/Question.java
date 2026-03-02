package com.tuwindi.famouk_backend.entity;

import com.tuwindi.famouk_backend.entity.enums.TypeQuestion;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "questions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Question {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String texte;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TypeQuestion type;

    @Column(nullable = false)
    private Integer points;

    // Relations
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "quiz_id", nullable = false)
    private Quiz quiz;

    @OneToMany(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<ReponseOption> reponseOptions = new ArrayList<>();

    @OneToMany(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ReponseUtilisateur> reponsesUtilisateurs = new HashSet<>();

    // Constructeur utilitaire
    public Question(String texte, TypeQuestion type, Integer points) {
        this.texte = texte;
        this.type = type;
        this.points = points;
    }

    // Méthodes utilitaires
    public void ajouterReponseOption(ReponseOption reponse) {
        reponseOptions.add(reponse);
        reponse.setQuestion(this);
    }

    public void supprimerReponseOption(ReponseOption reponse) {
        reponseOptions.remove(reponse);
        reponse.setQuestion(null);
    }

    public boolean isQcm() {
        return type == TypeQuestion.QCM;
    }

    public boolean isVraiFaux() {
        return type == TypeQuestion.VRAI_FAUX;
    }

    public boolean isReponseCourte() {
        return type == TypeQuestion.REPONSE_COURTE;
    }

    public List<ReponseOption> getReponsesCorrectes() {
        return reponseOptions.stream()
                .filter(ReponseOption::getEstCorrecte)
                .toList();
    }

    public int getNombreReponsesCorrectes() {
        return (int) reponseOptions.stream()
                .filter(ReponseOption::getEstCorrecte)
                .count();
    }
}
