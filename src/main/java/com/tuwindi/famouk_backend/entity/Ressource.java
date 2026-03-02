package com.tuwindi.famouk_backend.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;

@Entity
@Data
public class Ressource {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private String titre;

    @Column(columnDefinition = "LONGTEXT")
    private String description;

    private LocalDate datePublication;

    private String auteur;

    private String imageUrl;
}
