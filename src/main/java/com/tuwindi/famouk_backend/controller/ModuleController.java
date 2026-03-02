package com.tuwindi.famouk_backend.controller;

import com.tuwindi.famouk_backend.dto.mapper.ModuleMapper;
import com.tuwindi.famouk_backend.dto.request.ModuleRequestDTO;
import com.tuwindi.famouk_backend.dto.response.ModuleResponseDTO;
import com.tuwindi.famouk_backend.service.ModuleService;
import com.tuwindi.famouk_backend.entity.Module;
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
@RequestMapping("/modules")
@RequiredArgsConstructor
@Slf4j
public class ModuleController {
    private final ModuleService moduleService;
    private final ModuleMapper moduleMapper;

    @PostMapping("{formationId}")
    public ResponseEntity<ModuleResponseDTO> createModule(
            @PathVariable Long formationId,
            @Valid @RequestBody ModuleRequestDTO request) {

        log.info("Création d'un module pour la formation {}", formationId);

        Module module = new Module(
                request.titre(),
                request.description(),
                request.ordre(),
                request.dureeEstimee()
        );

        Module created = moduleService.createModule(formationId, module);
        ModuleResponseDTO moduleResponseDTO = moduleMapper.toResponse(created);
        return ResponseEntity.status(HttpStatus.CREATED).body(moduleResponseDTO);
    }

    /**
     * Récupère un module par ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<ModuleResponseDTO> getModuleById(@PathVariable Long id) {
        log.info("Récupération du module {}", id);

        Module module = moduleService.getModuleById(id);
        ModuleResponseDTO moduleResponseDTO = moduleMapper.toResponse(module);
        return ResponseEntity.ok(moduleResponseDTO);
    }

    /**
     * Récupère tous les modules d'une formation
     */
    @GetMapping
    public ResponseEntity<List<ModuleResponseDTO>> getModulesByFormation(
            @RequestParam Long formationId) {

        log.info("Récupération des modules de la formation {}", formationId);

        List<ModuleResponseDTO> modules = moduleService.getModulesByFormation(formationId)
                .stream()
                .map(moduleMapper::toResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(modules);
    }

    /**
     * Met à jour un module
     */
    @PutMapping("/{id}")
    public ResponseEntity<ModuleResponseDTO> updateModule(
            @PathVariable Long id,
            @Valid @RequestBody ModuleRequestDTO request) {

        log.info("Mise à jour du module {}", id);

        Module moduleDetails = new Module();
        moduleDetails.setTitre(request.titre());
        moduleDetails.setDescription(request.description());
        moduleDetails.setOrdre(request.ordre());
        moduleDetails.setDureeEstimee(request.dureeEstimee());

        Module updated = moduleService.updateModule(id, moduleDetails);
        ModuleResponseDTO moduleResponseDTO = moduleMapper.toResponse(updated);
        return ResponseEntity.ok(moduleResponseDTO);
    }

    /**
     * Supprime un module
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteModule(@PathVariable Long id) {
        log.info("Suppression du module {}", id);

        moduleService.deleteModule(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Réorganise les modules d'une formation
     */
    @PutMapping("/reorder")
    public ResponseEntity<Void> reorderModules(
            @RequestParam Long formationId,
            @RequestBody List<Long> moduleIds) {

        log.info("Réorganisation des modules de la formation {}", formationId);

        moduleService.reorderModules(formationId, moduleIds);
        return ResponseEntity.ok().build();
    }

    /**
     * Récupère les statistiques d'un module
     */
    @GetMapping("/{id}/stats")
    public ResponseEntity<Map<String, Object>> getModuleStats(@PathVariable Long id) {
        Module module = moduleService.getModuleById(id);

        Map<String, Object> stats = new HashMap<>();
        stats.put("nombreCours", module.getNombreCours());
        stats.put("hasQuiz", module.hasQuiz());
        stats.put("dureeEstimee", module.getDureeEstimee());

        return ResponseEntity.ok(stats);
    }
}
