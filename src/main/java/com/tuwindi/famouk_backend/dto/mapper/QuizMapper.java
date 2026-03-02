package com.tuwindi.famouk_backend.dto.mapper;

import com.tuwindi.famouk_backend.dto.request.QuizRequestDTO;
import com.tuwindi.famouk_backend.dto.response.QuizResponseDTO;
import com.tuwindi.famouk_backend.entity.Quiz;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface QuizMapper {
    Quiz toEntity (QuizRequestDTO quizRequestDTO);
    QuizResponseDTO toResponse(Quiz quiz);
}
