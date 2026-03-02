package com.tuwindi.famouk_backend.entity;


import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "head_images")
@Data
public class HeadImage {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String idHeadImage;

    private String image; // url or path
    private String pageName;
    
    @Column(columnDefinition = "LONGTEXT")
    private String description;

    // @ManyToOne(fetch = FetchType.LAZY)
    // @JoinColumn(name = "owner_id")
    // @ToString.Exclude @EqualsAndHashCode.Exclude
    private String ajouterPar;
    private String modifierPar;
}
