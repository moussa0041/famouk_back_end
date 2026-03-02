package com.tuwindi.famouk_backend.dto.mapper;

import com.tuwindi.famouk_backend.dto.request.ReponseOptionRequestDTO;
import com.tuwindi.famouk_backend.dto.response.ReponseOptionResponseDTO;
import com.tuwindi.famouk_backend.entity.ReponseOption;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ResponseOptionMapper {
    ReponseOption toEntity (ReponseOptionRequestDTO reponseOptionRequestDTO);
    ReponseOptionResponseDTO toResponse(ReponseOption reponseOption);
}
