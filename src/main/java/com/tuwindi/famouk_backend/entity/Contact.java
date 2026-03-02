package com.tuwindi.famouk_backend.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class Contact {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private String firstName;
    private String lastName;
    private String email;

    @Column(columnDefinition = "LONGTEXT")
    private String message;
}
