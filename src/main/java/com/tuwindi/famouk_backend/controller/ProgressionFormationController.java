package com.tuwindi.famouk_backend.controller;

import com.tuwindi.famouk_backend.dto.mapper.ProgressionFormationMapper;
import com.tuwindi.famouk_backend.dto.request.DemarrerFormationRequestDTO;
import com.tuwindi.famouk_backend.dto.response.ProgressionFormationResponseDTO;
import com.tuwindi.famouk_backend.entity.ProgressionFormation;
import com.tuwindi.famouk_backend.service.ProgressionFormationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
@Slf4j
@RequestMapping("/progressions")
public class ProgressionFormationController {

    private final ProgressionFormationService progressionService;
    private final ProgressionFormationMapper progressionFormationMapper;

    @PostMapping("/formations/{userId}")
    public ResponseEntity<ProgressionFormationResponseDTO> demarrerFormation(
            @PathVariable String userId,
            @Valid @RequestBody DemarrerFormationRequestDTO request) {

        log.info("Démarrage de la formation {} pour l'utilisateur {}", request.formationId(), userId);

        ProgressionFormation progression = progressionService.demarrerFormation(
                userId,
                request.formationId()
        );

        ProgressionFormationResponseDTO progressionFormationResponseDTO = progressionFormationMapper.toResponse(progression);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(progressionFormationResponseDTO);
    }

    @GetMapping("/formations/user/{userId}")
    public ResponseEntity<List<ProgressionFormationResponseDTO>> getMesProgressions(
            @PathVariable String userId) {

        log.info("Récupération des progressions pour l'utilisateur {}", userId);

        List<ProgressionFormationResponseDTO> progressions = progressionService
                .getMesProgressions(userId)
                .stream()
                .map(progressionFormationMapper::toResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(progressions);
    }

    @GetMapping("/formations/en-cours/{userId}")
    public ResponseEntity<List<ProgressionFormationResponseDTO>> getFormationsEnCours(
            @PathVariable String userId) {

        List<ProgressionFormationResponseDTO> progressions = progressionService
                .getFormationsEnCours(userId)
                .stream()
                .map(progressionFormationMapper::toResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(progressions);
    }

    @GetMapping("/formations/terminees/{userId}")
    public ResponseEntity<List<ProgressionFormationResponseDTO>> getFormationsTerminees(
            @PathVariable String userId) {

        List<ProgressionFormationResponseDTO> progressions = progressionService
                .getFormationsTerminees(userId)
                .stream()
                .map(progressionFormationMapper::toResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(progressions);
    }

    @GetMapping("/formations/{progressionId}")
    public ResponseEntity<ProgressionFormationResponseDTO> getProgression(
            @PathVariable Long progressionId) {

        ProgressionFormation progression = progressionService.getProgression(progressionId);
        ProgressionFormationResponseDTO progressionFormationResponseDTO = progressionFormationMapper.toResponse(progression);
        return ResponseEntity.ok(progressionFormationResponseDTO);
    }

    @PutMapping("/formations/{progressionId}")
    public ResponseEntity<ProgressionFormationResponseDTO> mettreAJourProgression(
            @PathVariable Long progressionId) {

        ProgressionFormation progression = progressionService.mettreAJourProgression(progressionId);
        ProgressionFormationResponseDTO progressionFormationResponseDTO = progressionFormationMapper.toResponse(progression);
        return ResponseEntity.ok(progressionFormationResponseDTO);
    }


    @PutMapping("/formations/{progressionId}/abandonner")
    public ResponseEntity<Void> abandonnerFormation(@PathVariable Long progressionId) {
        progressionService.abandonnerFormation(progressionId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getProgressionStats(@RequestParam String userId) {
        Map<String, Object> stats = new HashMap<>();
        stats.put("formationsEnCours", progressionService.countFormationsEnCours(userId));
        stats.put("formationsTerminees", progressionService.countFormationsTerminees(userId));
        stats.put("tempsTotal", progressionService.getTempsTotal(userId));
        stats.put("progressionMoyenne", progressionService.getProgressionMoyenne(userId));

        return ResponseEntity.ok(stats);
    }
}
