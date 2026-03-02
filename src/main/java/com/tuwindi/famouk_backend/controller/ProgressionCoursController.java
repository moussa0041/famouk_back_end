package com.tuwindi.famouk_backend.controller;

import com.tuwindi.famouk_backend.dto.response.ProgressionCoursResponseDTO;
import com.tuwindi.famouk_backend.entity.ProgressionCours;
import com.tuwindi.famouk_backend.service.ProgressionCoursService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("progressions/cours")
@RequiredArgsConstructor
@Slf4j
public class ProgressionCoursController {
    private final ProgressionCoursService progressionCoursService;

    /**
     * Marque un cours comme vu pour l'utilisateur connecté
     */
    @PutMapping("/marquer-vu/{coursId}/{userId}")
    public ResponseEntity<Map<String, Object>> marquerCoursCommeVu(
            @PathVariable Long coursId,
            @PathVariable String userId) {

        log.info("Marquage du cours {} comme vu pour l'utilisateur {}", coursId, userId);

        try {
            ProgressionCours progressionCours = progressionCoursService
                    .marquerCoursVuParUtilisateurEtCours(userId, coursId);

            // ⭐ Réponse simple sans relations
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Cours marqué comme terminé");
            response.put("progressionCoursId", progressionCours.getId());
            response.put("coursId", coursId);
            response.put("vu", progressionCours.getVu());
            response.put("dateVu", progressionCours.getDateVu());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Erreur lors du marquage du cours", e);

            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());

            return ResponseEntity.status(500).body(errorResponse);
        }
    }

}
