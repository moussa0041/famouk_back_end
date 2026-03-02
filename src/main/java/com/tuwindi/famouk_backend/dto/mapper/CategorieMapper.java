package com.tuwindi.famouk_backend.dto.mapper;

import com.tuwindi.famouk_backend.dto.request.CategorieRequest;
import com.tuwindi.famouk_backend.dto.response.CategorieResponse;
import com.tuwindi.famouk_backend.entity.Categorie;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CategorieMapper {
    Categorie toEntity (CategorieRequest categorieRequest);
    CategorieResponse toResponse(Categorie categorie);
}
