package com.tuwindi.famouk_backend.entity;

import com.tuwindi.famouk_backend.entity.enums.Role;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.ArrayList;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Inheritance(strategy = InheritanceType.JOINED)
@Entity
@SuperBuilder
public abstract class Utilisateur {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private String nom;

    private String prenom;

    @Column(unique = true)
    private String email;

    @Column(unique = true)
    private String telephone;

    private String motDePasse;

    private String photoUrl;

    @Enumerated(EnumType.STRING)
    private Role role;

    private String dateCreation;

    private boolean active = true;

    @OneToMany
    private List<Blog> blogs = new ArrayList<>();

    @OneToMany
    private List<Event> events = new ArrayList<>();

}
