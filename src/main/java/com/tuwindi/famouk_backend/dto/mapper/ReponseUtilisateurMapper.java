package com.tuwindi.famouk_backend.dto.mapper;

import com.tuwindi.famouk_backend.dto.request.ReponseUtilisateurRequestDTO;
import com.tuwindi.famouk_backend.entity.ReponseUtilisateur;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ReponseUtilisateurMapper {
    ReponseUtilisateur toEntitu(ReponseUtilisateurRequestDTO requestDTO);
}
