package com.tuwindi.famouk_backend.controller;

import com.tuwindi.famouk_backend.dto.request.QuestionRequestDTO;
import com.tuwindi.famouk_backend.dto.response.QuestionResponseDTO;
import com.tuwindi.famouk_backend.service.QuestionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("questions")
@RequiredArgsConstructor
public class QuestionController {

    private final QuestionService questionService;

    @PostMapping("{quizId}")
    public ResponseEntity<QuestionResponseDTO> create(@PathVariable Long quizId, @Valid @RequestBody QuestionRequestDTO request) {
        return new ResponseEntity<>(questionService.createQuestion(request, quizId), HttpStatus.CREATED);
    }

    @GetMapping("/quiz/{quizId}")
    public ResponseEntity<List<QuestionResponseDTO>> getByQuiz(@PathVariable Long quizId) {
        return ResponseEntity.ok(questionService.getQuestionsByQuiz(quizId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        questionService.deleteQuestion(id);
        return ResponseEntity.noContent().build();
    }
}
