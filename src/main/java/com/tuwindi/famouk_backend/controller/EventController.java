package com.tuwindi.famouk_backend.controller;

import com.tuwindi.famouk_backend.dto.request.BlogRequest;
import com.tuwindi.famouk_backend.dto.request.EventRequest;
import com.tuwindi.famouk_backend.dto.response.BlogResponse;
import com.tuwindi.famouk_backend.dto.response.EventResponse;
import com.tuwindi.famouk_backend.service.EventService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/event")
public class EventController {

    private final EventService eventService;
    private final ObjectMapper objectMapper;

    @PostMapping(consumes = {"multipart/form-data"})
    public ResponseEntity<EventResponse> creerEvent (
            @RequestPart("event") String eventRequest,
            @RequestPart(value = "images", required = true) MultipartFile[] images
    )throws IOException {
        EventRequest event = objectMapper.readValue(eventRequest, EventRequest.class);
        return ResponseEntity.status(HttpStatus.CREATED).body(eventService.addEvent(event, images));
    }

    @GetMapping
    public ResponseEntity<List<EventResponse>> afficherLesEvents(){
        return ResponseEntity.ok(eventService.getAllEvent());
    }

    @GetMapping("active")
    public ResponseEntity<List<EventResponse>> afficherTousLesEventActive(){
        return ResponseEntity.ok(eventService.getEventActive());
    }

    @GetMapping("{id}")
    public ResponseEntity<EventResponse> afficherEvent(@PathVariable String id){
        return ResponseEntity.ok(eventService.getEventById(id));
    }

    @PutMapping("{id}")
    public ResponseEntity<EventResponse> modifierEvent (@PathVariable String id, @RequestBody EventRequest eventRequest){
        return ResponseEntity.ok(eventService.update(id, eventRequest));
    }

    @PostMapping("active/{id}")
    public ResponseEntity<Void> activeEvent(@PathVariable String id){
        eventService.activate(id);
        return null;
    }

    @PostMapping("desactive/{id}")
    public ResponseEntity<Void> deactiveEvent(@PathVariable String id){
        eventService.deactivate(id);
        return null;
    }

    @DeleteMapping("{id}")
    public boolean supprimet(@PathVariable String id){
        return eventService.deleteEvent(id);
    }
}
