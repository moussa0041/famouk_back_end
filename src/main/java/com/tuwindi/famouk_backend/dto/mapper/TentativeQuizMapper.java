package com.tuwindi.famouk_backend.dto.mapper;

import com.tuwindi.famouk_backend.dto.response.TentativeQuizResponseDTO;
import com.tuwindi.famouk_backend.entity.TentativeQuiz;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TentativeQuizMapper {
    TentativeQuizResponseDTO toResponse(TentativeQuiz tentativeQuiz);
}
