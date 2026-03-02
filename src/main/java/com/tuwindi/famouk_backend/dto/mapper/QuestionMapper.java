package com.tuwindi.famouk_backend.dto.mapper;


import com.tuwindi.famouk_backend.dto.request.QuestionRequestDTO;
import com.tuwindi.famouk_backend.dto.response.QuestionResponseDTO;
import com.tuwindi.famouk_backend.entity.Question;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface QuestionMapper {
    Question toEntity (QuestionRequestDTO questionRequestDTO);
    QuestionResponseDTO toResponse(Question question);
}
