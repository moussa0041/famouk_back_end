package com.tuwindi.famouk_backend.entity;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.tuwindi.famouk_backend.entity.enums.TypeCategorie;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "categories")
@Data
public class Categorie {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private String nom;

    @Enumerated(EnumType.STRING)
    private TypeCategorie typeCategorie;

    @Column(columnDefinition = "LONGTEXT")
    private String description;

    private boolean active = true;

    @OneToMany(mappedBy = "categorie", cascade = CascadeType.ALL, orphanRemoval = true)
    @ToString.Exclude @EqualsAndHashCode.Exclude
    // @JsonManagedReference
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "blogs"})
    private List<Blog> blogs = new ArrayList<>();

    @OneToMany(mappedBy = "categorie", cascade = CascadeType.ALL, orphanRemoval = true)
    @ToString.Exclude @EqualsAndHashCode.Exclude
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "blogs"})
    private List<Event> events = new ArrayList<>();
}
