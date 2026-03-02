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
@Table(name = "events")
@Data
public class Event {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private String titre;

    @Column(columnDefinition = "LONGTEXT")
    private String description;

    @OneToMany(mappedBy = "events", cascade = CascadeType.ALL)
    @JsonManagedReference("events-media")
    private List<Media> media = new ArrayList<>();

    private LocalDate dateCreation;
    private LocalDate dateDebutEvent;
    private LocalDate dateFinEvent;
    private String lieu;



    // @ManyToOne(fetch = FetchType.LAZY)
    // @JoinColumn(name = "organisateur_id")
    // @ToString.Exclude @EqualsAndHashCode.Exclude
    // private User organisateur;
    
     private String organisateur;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categorie_id")
    @ToString.Exclude @EqualsAndHashCode.Exclude
    // @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "blogs"})
    @JsonIgnoreProperties({"events", "blogs", "hibernateLazyInitializer", "handler"})
    private Categorie categorie;

    private boolean active = true;
}
