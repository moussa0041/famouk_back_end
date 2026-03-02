package com.tuwindi.famouk_backend.dto.mapper;


import com.tuwindi.famouk_backend.config.AppProperties;
import com.tuwindi.famouk_backend.dto.response.MediaResponseDTO;
import com.tuwindi.famouk_backend.entity.Media;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.beans.factory.annotation.Autowired;

@Mapper(componentModel = "spring")
public abstract class MediaMapper {

    @Autowired
    protected AppProperties appProperties;

    @Mapping(target = "webPath",
            expression = "java(appProperties.getBaseUrl() + \"/\" + media.getFilePath())")
    public abstract MediaResponseDTO toResponse(Media media);
}