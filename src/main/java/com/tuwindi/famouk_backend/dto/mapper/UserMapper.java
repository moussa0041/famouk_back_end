package com.tuwindi.famouk_backend.dto.mapper;

import com.tuwindi.famouk_backend.dto.request.SignUp;
import com.tuwindi.famouk_backend.dto.response.UserResponseDTO;
import com.tuwindi.famouk_backend.entity.Admin;
import com.tuwindi.famouk_backend.entity.Apprenat;
import com.tuwindi.famouk_backend.entity.Utilisateur;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "role", constant = "ADMIN")
    Admin toEntityAdmin(SignUp signUp);
    UserResponseDTO toResponseAdmn(Admin admin);


    @Mapping(target = "id", ignore = true)
    @Mapping(target = "role", constant = "APPRENANT")
    Apprenat toEntityApprenat(SignUp signUp);
    UserResponseDTO toResponseApprenat(Apprenat apprenat);
}
