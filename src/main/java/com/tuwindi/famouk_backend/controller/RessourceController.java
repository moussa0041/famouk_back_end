package com.tuwindi.famouk_backend.controller;

import com.tuwindi.famouk_backend.entity.Ressource;
import com.tuwindi.famouk_backend.service.RessourceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("ressource")
public class RessourceController {

    private final RessourceService ressourceService;
    private final ObjectMapper objectMapper;

    @PostMapping(consumes = {"multipart/form-data"})
    public ResponseEntity<Ressource> createRessource(
            @RequestPart("ressource") String ressource, @RequestPart(value = "image") MultipartFile imageFile
    )throws IOException {
        Ressource ressource1 = objectMapper.readValue(ressource, Ressource.class);
        Ressource createdRessource = ressourceService.createRessource(ressource1,imageFile);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdRessource);
    }

    @GetMapping
    public ResponseEntity<List<Ressource>> getAllRessource(){
        return ResponseEntity.status(HttpStatus.OK).body(ressourceService.getAllRessource());
    }

    @GetMapping("{id}")
    public ResponseEntity<Ressource> getRessource(@PathVariable String id){
        return ResponseEntity.status(HttpStatus.OK).body(ressourceService.getById(id));
    }

    @DeleteMapping("{id}")
    public ResponseEntity<Void> supprimerRessource(@PathVariable String id){
        ressourceService.deleteRessource(id);
        return ResponseEntity.ok().build();
    }

}
