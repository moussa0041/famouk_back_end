package com.tuwindi.famouk_backend.controller;


import com.tuwindi.famouk_backend.dto.mapper.FormationMapper;
import com.tuwindi.famouk_backend.dto.request.FormationRequest;
import com.tuwindi.famouk_backend.dto.response.FormationResponse;
import com.tuwindi.famouk_backend.entity.Formation;
import com.tuwindi.famouk_backend.service.FormationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@RestController
@RequestMapping("/formation")
@Slf4j
public class FormationController {
    private final FormationService formationService;
    private final FormationMapper formationMapper;
    private final ObjectMapper objectMapper;

    @PostMapping(consumes = {"multipart/form-data"})
    public ResponseEntity<FormationResponse> ajouterFormation (
            @RequestPart("formation") String formationRequest,
            @RequestPart(value = "images", required = true) MultipartFile imageFile
    )throws IOException {
        FormationRequest formation = objectMapper.readValue(formationRequest, FormationRequest.class);
        Formation createdFormation = formationService.createFormation(formation, imageFile);
        FormationResponse formationResponse = formationMapper.toResponse(createdFormation);
        return ResponseEntity.status(HttpStatus.CREATED).body(formationResponse);
    }

    @GetMapping
    public ResponseEntity<List<FormationResponse>> getAllFormations(
            @RequestParam(required = false, defaultValue = "true") boolean activeOnly) {
        log.info("Récupération des formations (actives seulement: {})", activeOnly);

        List<Formation> formations = activeOnly ?
                formationService.getAllActiveFormations() :
                formationService.getAllFormations();

        List<FormationResponse> response = formations.stream()
                .map(formationMapper::toResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FormationResponse> getFormationById(@PathVariable Long id) {
        Formation formation = formationService.getFormationById(id);
        FormationResponse formationResponse = formationMapper.toResponse(formation);
        return ResponseEntity.ok(formationResponse);
    }

    @PostMapping
    public ResponseEntity<List<FormationResponse>> searchFormations(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String categorie,
            @RequestParam(required = false) String niveau,
            @RequestParam(required = false) Integer maxDuree) {

        log.info("Recherche de formations avec filtres");

        List<Formation> formations;
        if (keyword != null && !keyword.isEmpty()) {
            formations = formationService.searchFormations(keyword);
        } else {
            formations = formationService.searchFormationsWithFilters(categorie, niveau, maxDuree);
        }

        List<FormationResponse> response = formations.stream().map(formationMapper::toResponse).collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/categories")
    public ResponseEntity<List<String>> getAllCategories() {
        return ResponseEntity.ok(formationService.getAllCategories());
    }

    @GetMapping("/niveaux")
    public ResponseEntity<List<String>> getAllNiveaux() {
        return ResponseEntity.ok(formationService.getAllNiveaux());
    }

    @GetMapping("/popular")
    public ResponseEntity<List<FormationResponse>> getMostPopular() {
        List<FormationResponse> formations = formationService.getMostPopularFormations()
                .stream()
                .map(formationMapper::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(formations);
    }

    @GetMapping("/recent")
    public ResponseEntity<List<FormationResponse>> getRecent() {
        List<FormationResponse> formations = formationService.getRecentFormations()
                .stream()
                .map(formationMapper::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(formations);
    }

    @PutMapping("/{id}")
    public ResponseEntity<FormationResponse> updateFormation(
            @PathVariable Long id,
            @Valid @RequestBody FormationRequest request) {

        Formation formationDetails = new Formation();
        formationDetails.setTitre(request.titre());
        formationDetails.setDescription(request.description());
        formationDetails.setCategorie(request.categorie());
        formationDetails.setDureeEstimee(request.dureeEstimee());
        formationDetails.setNiveau(request.niveau());

        Formation updated = formationService.updateFormation(id, formationDetails);
        FormationResponse formationResponse = formationMapper.toResponse(updated);
        return ResponseEntity.ok(formationResponse);
    }

    @PutMapping("/{id}/publish")
    public ResponseEntity<Void> publishFormation(@PathVariable Long id) {
        formationService.publishFormation(id);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}/unpublish")
    public ResponseEntity<Void> unpublishFormation(@PathVariable Long id) {
        formationService.unpublishFormation(id);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFormation(@PathVariable Long id) {
        formationService.deleteFormation(id);
        return ResponseEntity.noContent().build();
    }

}
