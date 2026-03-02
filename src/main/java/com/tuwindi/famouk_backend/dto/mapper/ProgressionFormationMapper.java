package com.tuwindi.famouk_backend.dto.mapper;

import com.tuwindi.famouk_backend.dto.response.ProgressionFormationResponseDTO;
import com.tuwindi.famouk_backend.entity.ProgressionFormation;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ProgressionFormationMapper {
    ProgressionFormationResponseDTO toResponse (ProgressionFormation progressionFormation);
}
