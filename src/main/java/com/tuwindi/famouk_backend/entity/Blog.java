package com.tuwindi.famouk_backend.entity;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


@Entity
@Table(name = "blogs")
@Data
public class Blog {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private String titre;

    @Column(columnDefinition = "LONGTEXT")
    private String description;

    @OneToMany(mappedBy = "blogs", cascade = CascadeType.ALL)
    @JsonManagedReference("blogs-media")
    private List<Media> media = new ArrayList<>();

    private LocalDate dateCreation;
    private LocalDate datePublication;

    // auteur (user)
    private String auteur;

    // catégorie
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categorie_id")
    @ToString.Exclude @EqualsAndHashCode.Exclude
    // @JsonBackReference
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "blogs"})
    private Categorie categorie;

    private boolean active = true;
}
