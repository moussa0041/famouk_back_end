package com.tuwindi.famouk_backend.dto.mapper;

import com.tuwindi.famouk_backend.dto.request.BlogRequest;
import com.tuwindi.famouk_backend.dto.response.BlogResponse;
import com.tuwindi.famouk_backend.entity.Blog;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = { MediaMapper.class})
public interface BlogMapper {
    Blog toEntity (BlogRequest blogRequest);
    BlogResponse toResponse(Blog blog);
}
