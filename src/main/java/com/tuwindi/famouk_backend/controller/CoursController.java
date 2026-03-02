package com.tuwindi.famouk_backend.controller;

import com.tuwindi.famouk_backend.dto.mapper.CourMapper;
import com.tuwindi.famouk_backend.dto.request.CoursRequestDTO;
import com.tuwindi.famouk_backend.dto.response.CoursResponseDTO;
import com.tuwindi.famouk_backend.entity.Cours;
import com.tuwindi.famouk_backend.entity.enums.TypeContenu;
import com.tuwindi.famouk_backend.service.CoursService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/cours")
@RequiredArgsConstructor
@Slf4j
public class CoursController {

    private final CoursService coursService;
    private final CourMapper courMapper;

    @PostMapping("{moduleId}")
    public ResponseEntity<CoursResponseDTO> createCours(
            @PathVariable Long moduleId,
            @RequestPart("cours") CoursRequestDTO cours,
            @RequestPart(value = "fichier", required = false) MultipartFile fichier
        ) throws IOException {
        CoursResponseDTO response = coursService.createCours(moduleId, cours, fichier);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Récupère un cours par ID
     */

    @GetMapping("/{id}")
    public ResponseEntity<CoursResponseDTO> getCoursById(@PathVariable Long id) {
        log.info("Récupération du cours {}", id);

        Cours cours = coursService.getCoursById(id);
        CoursResponseDTO coursResponseDTO = courMapper.toResponse(cours);
        return ResponseEntity.ok(coursResponseDTO);
    }

    /**
     * Récupère tous les cours d'un module
     */
    @GetMapping
    public ResponseEntity<List<CoursResponseDTO>> getCoursByModule(
            @RequestParam Long moduleId) {

        log.info("Récupération des cours du module {}", moduleId);

        List<CoursResponseDTO> cours = coursService.getCoursByModule(moduleId)
                .stream()
                .map(courMapper::toResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(cours);
    }

    /**
     * Récupère les cours par type de contenu
     */
    @GetMapping("/type/{typeContenu}")
    public ResponseEntity<List<CoursResponseDTO>> getCoursByType(
            @PathVariable TypeContenu typeContenu) {

        log.info("Récupération des cours de type {}", typeContenu);

        List<CoursResponseDTO> cours = coursService.getCoursByTypeContenu(typeContenu)
                .stream()
                .map(courMapper::toResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(cours);
    }

    /**
     * Met à jour un cours
     */
//    @PutMapping("/{id}")
//    public ResponseEntity<CoursResponseDTO> updateCours(
//            @PathVariable Long id,
//            @Valid @RequestBody CoursRequestDTO request) {
//
//        log.info("Mise à jour du cours {}", id);
//
//        Cours coursDetails = new Cours();
//        coursDetails.setTitre(request.titre());
//        coursDetails.setContenu(request.contenu());
//        coursDetails.setTypeContenu(request.typeContenu());
//        coursDetails.setVideoUrl(request.videoUrl());
//        coursDetails.setDocumentUrl(request.documentUrl());
//        coursDetails.setOrdre(request.ordre());
//
//        Cours updated = coursService.updateCours(id, coursDetails);
//        CoursResponseDTO coursResponseDTO = courMapper.toResponse(updated);
//        return ResponseEntity.ok(coursResponseDTO);
//    }

    /**
     * Supprime un cours
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCours(@PathVariable Long id) {
        log.info("Suppression du cours {}", id);

        coursService.deleteCours(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Réorganise les cours d'un module
     */
    @PutMapping("/reorder")
    public ResponseEntity<Void> reorderCours(
            @RequestParam Long moduleId,
            @RequestBody List<Long> coursIds) {

        log.info("Réorganisation des cours du module {}", moduleId);

        coursService.reorderCours(moduleId, coursIds);
        return ResponseEntity.ok().build();
    }

    /**
     * Upload une vidéo pour un cours
     */
    @PutMapping("/{id}/video")
    public ResponseEntity<CoursResponseDTO> uploadVideo(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {

        log.info("Upload de vidéo pour le cours {}", id);

        String videoUrl = request.get("videoUrl");
        Cours updated = coursService.uploadVideo(id, videoUrl);
        CoursResponseDTO coursResponseDTO = courMapper.toResponse(updated);
        return ResponseEntity.ok(coursResponseDTO);
    }

    /**
     * Upload un document pour un cours
     */
    @PutMapping("/{id}/document")
    public ResponseEntity<CoursResponseDTO> uploadDocument(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {

        log.info("Upload de document pour le cours {}", id);

        String documentUrl = request.get("documentUrl");
        TypeContenu typeContenu = TypeContenu.valueOf(request.get("typeContenu"));

        Cours updated = coursService.uploadDocument(id, documentUrl, typeContenu);
        CoursResponseDTO coursResponseDTO = courMapper.toResponse(updated);
        return ResponseEntity.ok(coursResponseDTO);
    }
}
