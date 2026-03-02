package com.tuwindi.famouk_backend.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
public class Media {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    private String fileName;

    private String fileType;

    private String filePath;

    @ManyToOne
    @JsonBackReference("events-media")
    @JoinColumn(name = "events_id")
    private Event events;

    @ManyToOne
    @JsonBackReference("blogs-media")
    @JoinColumn(name = "blogs_id")
    private Blog blogs;

    @ManyToOne
    @JsonBackReference("formations-media")
    @JoinColumn(name = "formations_id")
    private Formation formations;

    @OneToOne
    private Ressource ressource;
}
