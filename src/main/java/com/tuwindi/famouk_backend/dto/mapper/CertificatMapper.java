package com.tuwindi.famouk_backend.dto.mapper;

import com.tuwindi.famouk_backend.dto.response.CertificatResponseDTO;
import com.tuwindi.famouk_backend.entity.Certificat;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CertificatMapper {
    CertificatResponseDTO toResponse(Certificat certificat);
}
