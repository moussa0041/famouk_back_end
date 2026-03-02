package com.tuwindi.famouk_backend.dto.mapper;


import com.tuwindi.famouk_backend.dto.request.FormationRequest;
import com.tuwindi.famouk_backend.dto.response.FormationResponse;
import com.tuwindi.famouk_backend.entity.Formation;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface FormationMapper {
    Formation toEntity(FormationRequest formationRequest);
    FormationResponse toResponse(Formation formation);
}
