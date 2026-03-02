package com.tuwindi.famouk_backend.dto.mapper;


import com.tuwindi.famouk_backend.dto.request.EventRequest;
import com.tuwindi.famouk_backend.dto.response.EventResponse;
import com.tuwindi.famouk_backend.entity.Event;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = { MediaMapper.class})
public interface EventMapper {
    Event toEntity(EventRequest eventRequest);
    EventResponse toResponse(Event event);
}
