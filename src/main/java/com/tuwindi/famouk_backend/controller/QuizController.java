package com.tuwindi.famouk_backend.controller;


import com.tuwindi.famouk_backend.dto.mapper.QuestionMapper;
import com.tuwindi.famouk_backend.dto.mapper.QuizMapper;
import com.tuwindi.famouk_backend.dto.mapper.ReponseUtilisateurMapper;
import com.tuwindi.famouk_backend.dto.mapper.TentativeQuizMapper;
import com.tuwindi.famouk_backend.dto.request.QuestionRequestDTO;
import com.tuwindi.famouk_backend.dto.request.QuizRequestDTO;
import com.tuwindi.famouk_backend.dto.request.ReponseUtilisateurRequestDTO;
import com.tuwindi.famouk_backend.dto.response.QuizResponseDTO;
import com.tuwindi.famouk_backend.dto.response.TentativeQuizResponseDTO;
import com.tuwindi.famouk_backend.entity.Question;
import com.tuwindi.famouk_backend.entity.Quiz;
import com.tuwindi.famouk_backend.entity.ReponseUtilisateur;
import com.tuwindi.famouk_backend.entity.TentativeQuiz;
import com.tuwindi.famouk_backend.service.QuizService;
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
@RequestMapping("/quiz")
@RequiredArgsConstructor
@Slf4j
public class QuizController {

    private final QuizService quizService;
    private final QuizMapper quizMapper;
    private final TentativeQuizMapper tentativeQuizMapper;
    private final QuestionMapper questionMapper;
    private final ReponseUtilisateurMapper reponseUtilisateurMapper;

    @PostMapping("{moduleId}")
    public ResponseEntity<QuizResponseDTO> createQuiz(
            @PathVariable Long moduleId,
            @Valid @RequestBody QuizRequestDTO request) {

        log.info("Création d'un quiz pour le module {}", moduleId);

        Quiz quiz = new Quiz(
                request.titre(),
                request.description(),
                request.duree(),
                request.scoreMinimum(),
                request.nombreTentatives()
        );

        Quiz created = quizService.createQuiz(moduleId, quiz);
        QuizResponseDTO quizResponseDTO = quizMapper.toResponse(created);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(quizResponseDTO);
    }

    /**
     * Récupère un quiz par ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<QuizResponseDTO> getQuizById(@PathVariable Long id) {
        log.info("Récupération du quiz {}", id);

        Quiz quiz = quizService.getQuizById(id);
        QuizResponseDTO quizResponseDTO = quizMapper.toResponse(quiz);
        return ResponseEntity.ok(quizResponseDTO);
    }

    /**
     * Récupère le quiz d'un module
     */
    @GetMapping("/module/{moduleId}")
    public ResponseEntity<QuizResponseDTO> getQuizByModule(@PathVariable Long moduleId) {
        log.info("Récupération du quiz du module {}", moduleId);

        Quiz quiz = quizService.getQuizByModule(moduleId);
        QuizResponseDTO quizResponseDTO = quizMapper.toResponse(quiz);
        return ResponseEntity.ok(quizResponseDTO);
    }

    /**
     * Met à jour un quiz
     */
    @PutMapping("/{id}")
    public ResponseEntity<QuizResponseDTO> updateQuiz(
            @PathVariable Long id,
            @Valid @RequestBody QuizRequestDTO request) {

        log.info("Mise à jour du quiz {}", id);

        Quiz quizDetails = new Quiz();
        quizDetails.setTitre(request.titre());
        quizDetails.setDescription(request.description());
        quizDetails.setDuree(request.duree());
        quizDetails.setScoreMinimum(request.scoreMinimum());
        quizDetails.setNombreTentatives(request.nombreTentatives());

        Quiz updated = quizService.updateQuiz(id, quizDetails);

        QuizResponseDTO quizResponseDTO = quizMapper.toResponse(updated);

        return ResponseEntity.ok(quizResponseDTO);
    }

    /**
     * Supprime un quiz
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteQuiz(@PathVariable Long id) {
        log.info("Suppression du quiz {}", id);

        quizService.deleteQuiz(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Soumet une tentative de quiz
     */
    @PostMapping("/tentatives/{userId}/{quizId}")
    public ResponseEntity<TentativeQuizResponseDTO> soumettreQuiz(
            @PathVariable String userId,
            @PathVariable Long quizId,
            @Valid @RequestBody List<ReponseUtilisateurRequestDTO> reponsesRequest) {

        log.info("Soumission du quiz {} par l'utilisateur {}", quizId, userId);

        return ResponseEntity.status(HttpStatus.CREATED).body(quizService.soumettreQuiz(userId, quizId, reponsesRequest));
    }

    /**
     * Récupère les tentatives d'un utilisateur pour un quiz
     */
    @GetMapping("/tentatives")
    public ResponseEntity<List<TentativeQuizResponseDTO>> getTentatives(
            @RequestParam String userId,
            @RequestParam Long quizId) {

        log.info("Récupération des tentatives pour le quiz {}", quizId);

        List<TentativeQuizResponseDTO> tentatives = quizService.getTentatives(userId, quizId)
                .stream()
                .map(tentativeQuizMapper::toResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(tentatives);
    }

    /**
     * Récupère la meilleure tentative
     */
    @GetMapping("/tentatives/meilleure")
    public ResponseEntity<TentativeQuizResponseDTO> getMeilleureTentative(
            @RequestParam String userId,
            @RequestParam Long quizId) {

        log.info("Récupération de la meilleure tentative");

        TentativeQuiz tentative = quizService.getMeilleureTentative(userId, quizId);
        TentativeQuizResponseDTO tentativeQuizResponseDTO = tentativeQuizMapper.toResponse(tentative);
        return ResponseEntity.ok(tentativeQuizResponseDTO);
    }

    /**
     * Récupère la dernière tentative
     */
    @GetMapping("/tentatives/derniere")
    public ResponseEntity<TentativeQuizResponseDTO> getDerniereTentative(
            @RequestParam String userId,
            @RequestParam Long quizId) {

        log.info("Récupération de la dernière tentative");

        TentativeQuiz tentative = quizService.getDerniereTentative(userId, quizId);
        TentativeQuizResponseDTO tentativeQuizResponseDTO = tentativeQuizMapper.toResponse(tentative);
        return ResponseEntity.ok(tentativeQuizResponseDTO);
    }

    /**
     * Vérifie si l'utilisateur a réussi le quiz
     */
    @GetMapping("/tentatives/reussi")
    public ResponseEntity<Map<String, Boolean>> hasPassedQuiz(
            @RequestParam String userId,
            @RequestParam Long quizId) {

        boolean passed = quizService.hasPassedQuiz(userId, quizId);
        Map<String, Boolean> response = new HashMap<>();
        response.put("reussi", passed);

        return ResponseEntity.ok(response);
    }

    /**
     * Récupère le nombre de tentatives restantes
     */
    @GetMapping("/tentatives/restantes")
    public ResponseEntity<Map<String, Integer>> getTentativesRestantes(
            @RequestParam String userId,
            @RequestParam Long quizId) {

        int restantes = quizService.getTentativesRestantes(userId, quizId);
        Map<String, Integer> response = new HashMap<>();
        response.put("tentativesRestantes", restantes);

        return ResponseEntity.ok(response);
    }

    /**
     * Récupère les statistiques d'un quiz
     */
    @GetMapping("/{id}/stats")
    public ResponseEntity<Map<String, Object>> getQuizStatistics(@PathVariable Long id) {
        Object[] stats = quizService.getQuizStatistics(id);

        Map<String, Object> response = new HashMap<>();
        response.put("nombreTentatives", stats[0]);
        response.put("scoreMoyen", stats[1]);
        response.put("tauxReussite", stats[2]);

        return ResponseEntity.ok(response);
    }
}
