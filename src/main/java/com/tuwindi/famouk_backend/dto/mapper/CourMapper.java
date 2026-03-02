package com.tuwindi.famouk_backend.dto.mapper;

import com.tuwindi.famouk_backend.dto.request.CoursRequestDTO;
import com.tuwindi.famouk_backend.dto.response.CoursResponseDTO;
import com.tuwindi.famouk_backend.entity.Cours;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CourMapper {
    Cours toEntity(CoursRequestDTO coursRequestDTO);
    CoursResponseDTO toResponse(Cours cours);
}
