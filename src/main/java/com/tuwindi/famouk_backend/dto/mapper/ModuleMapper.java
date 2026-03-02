package com.tuwindi.famouk_backend.dto.mapper;

import com.tuwindi.famouk_backend.dto.request.ModuleRequestDTO;
import com.tuwindi.famouk_backend.dto.response.ModuleResponseDTO;
import com.tuwindi.famouk_backend.entity.Module;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ModuleMapper {
    Module toEntity(ModuleRequestDTO moduleRequestDTO);
    ModuleResponseDTO toResponse(Module module);
}
