package com.tuwindi.famouk_backend.service;

import com.tuwindi.famouk_backend.dto.mapper.QuestionMapper;
import com.tuwindi.famouk_backend.dto.request.QuestionRequestDTO;
import com.tuwindi.famouk_backend.dto.request.ReponseOptionRequestDTO;
import com.tuwindi.famouk_backend.dto.response.QuestionResponseDTO;
import com.tuwindi.famouk_backend.entity.Question;
import com.tuwindi.famouk_backend.entity.Quiz;
import com.tuwindi.famouk_backend.entity.ReponseOption;
import com.tuwindi.famouk_backend.repository.QuestionRepository;
import com.tuwindi.famouk_backend.repository.QuizRepository;
import com.tuwindi.famouk_backend.repository.ReponseOptionRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class QuestionService {
    private final QuestionRepository questionRepository;
    private final QuizRepository quizRepository;
    private final QuestionMapper questionMapper;
    private final ReponseOptionRepository reponseOptionRepository;

    @Transactional
    public QuestionResponseDTO createQuestion(QuestionRequestDTO request, Long quizId) {
        log.debug("Ajout d'une question au quiz ID : {}", quizId);

        // 1. Récupérer le quiz (vérifie s'il existe)
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new EntityNotFoundException("Quiz non trouvé avec l'ID : " + quizId));

        // 2. Créer l'entité Question
        Question question = new Question();
        question.setTexte(request.texte());
        question.setType(request.type());
        question.setPoints(request.points());
        question.setQuiz(quiz);


        // 3. Gérer les options de réponse (si présentes dans le DTO)
        if (request.reponseOptions() != null && !request.reponseOptions().isEmpty()) {
            for (ReponseOptionRequestDTO optionDTO : request.reponseOptions()) {
                ReponseOption option = new ReponseOption();
                option.setTexte(optionDTO.texte());
                option.setEstCorrecte(optionDTO.estCorrecte());
                option.setQuestion(question);

                question.ajouterReponseOption(option);
            }
        }
        Question savedQuestion = questionRepository.save(question);

        return questionMapper.toResponse(savedQuestion);
    }

    @Transactional()
    public List<QuestionResponseDTO> getQuestionsByQuiz(Long quizId) {
        return questionRepository.findByQuizId(quizId).stream()
                .map(questionMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public void deleteQuestion(Long id) {
        if (!questionRepository.existsById(id)) {
            throw new EntityNotFoundException("Question non trouvée");
        }
        questionRepository.deleteById(id);
    }
}
