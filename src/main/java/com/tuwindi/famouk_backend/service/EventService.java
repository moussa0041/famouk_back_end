package com.tuwindi.famouk_backend.service;

import com.tuwindi.famouk_backend.config.AppProperties;
import com.tuwindi.famouk_backend.dto.mapper.EventMapper;
import com.tuwindi.famouk_backend.dto.request.EventRequest;
import com.tuwindi.famouk_backend.dto.response.BlogResponse;
import com.tuwindi.famouk_backend.dto.response.EventResponse;
import com.tuwindi.famouk_backend.entity.Blog;
import com.tuwindi.famouk_backend.entity.Categorie;
import com.tuwindi.famouk_backend.entity.Event;
import com.tuwindi.famouk_backend.entity.Media;
import com.tuwindi.famouk_backend.repository.CategorieRepository;
import com.tuwindi.famouk_backend.repository.EventRepository;
import com.tuwindi.famouk_backend.repository.MediaRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EventService {

    private final EventRepository eventRepository;
    private final EventMapper eventMapper;
    private final CategorieRepository categorieRepository;
    private final MediaRepository mediaRepository;
    private final AppProperties appProperties;

    private final String S = File.separator;
    private final String userHome = System.getProperty("user.home");
    private final String UPLOAD_DIR = userHome + S + "Desktop" + S + "uploads" + S + "event";

    public EventResponse addEvent (EventRequest eventRequest, MultipartFile[] images) {
        Categorie categorie = categorieRepository.findById(eventRequest.categorieId()).orElseThrow(()-> new RuntimeException("Categorie non trouver"));
        Event event = new Event();
        event.setTitre(eventRequest.titre());
        event.setDescription(eventRequest.description());
        event.setDateCreation(LocalDate.now());
        event.setDateDebutEvent(eventRequest.dateDebutEvent());
        event.setDateFinEvent(eventRequest.dateFinEvent());
        event.setCategorie(categorie);
        event.setLieu(eventRequest.lieu());
        event.setOrganisateur(eventRequest.organisateur());

        eventRepository.save(event);

        if (images != null ){
            // 2. Enregistrer les images
            Path uploadPath = Paths.get(appProperties.getUploadDir(),
                    "event",
                    String.valueOf(event.getId()));
            if (!Files.exists(uploadPath)) {
                try {
                    Files.createDirectories(uploadPath);
                } catch (IOException e) {
                    throw new RuntimeException("Impossible de créer le dossier d'upload.", e);
                }
            }

            for (MultipartFile file : images) {
                if (!file.isEmpty()) {
                    try {
                        String fileName = Paths.get(file.getOriginalFilename()).getFileName().toString();
                        Path relativePath = Paths.get("event", String.valueOf(event.getId()), fileName);
                        Path fullPath = Paths.get(appProperties.getUploadDir()).resolve(relativePath);
                        Files.copy(file.getInputStream(), fullPath, StandardCopyOption.REPLACE_EXISTING);

                        Media media = new Media();
                        media.setFileName(fileName);
                        media.setFileType(file.getContentType());
                        media.setFilePath(relativePath.toString().replace("\\", "/"));
                        media.setEvents(event);
                        event.getMedia().add(media);

                        mediaRepository.save(media);

                    } catch (IOException e) {
                        throw new RuntimeException("Erreur lors de l'enregistrement du fichier " + file.getOriginalFilename(), e);
                    }
                }
            }
        }
        return eventMapper.toResponse(event);
    }

    public List<EventResponse> getAllEvent () {
        List<Event> events = eventRepository.findAll();
        return events.stream().map(eventMapper::toResponse).toList();
    }

    public EventResponse getEventById(String id){
        Event event = eventRepository.findById(id).orElseThrow(()-> new EntityNotFoundException("Event introuvable"));
        return eventMapper.toResponse(event);
    }

    public EventResponse update(String id, EventRequest eventRequest){
        Event event = eventRepository.findById(id).orElseThrow(()-> new EntityNotFoundException("Event introuvable"));

        Categorie categorie = categorieRepository.findById(eventRequest.categorieId()).orElseThrow(()-> new RuntimeException("Categorie non trouver"));

        event.setTitre(eventRequest.titre());
        event.setDescription(eventRequest.description());
        event.setDateCreation(LocalDate.now());
        event.setDateDebutEvent(eventRequest.dateDebutEvent());
        event.setDateFinEvent(eventRequest.dateFinEvent());
        event.setCategorie(categorie);
        event.setLieu(eventRequest.lieu());
        event.setOrganisateur(eventRequest.organisateur());

        eventRepository.save(event);

        return eventMapper.toResponse(event);
    }

    public void deactivate(String id){
        Event event = eventRepository.findById(id).orElseThrow(()-> new EntityNotFoundException("Event introuvable"));
        event.setActive(false);
        eventRepository.save(event);
    }
    public void activate(String id){
        Event event = eventRepository.findById(id).orElseThrow(()-> new EntityNotFoundException("Event introuvable"));
        event.setActive(true);
        eventRepository.save(event);
    }

    public boolean deleteEvent(String id) {
        Event event = eventRepository.findById(id).orElseThrow(()-> new EntityNotFoundException("Event introuvable"));
        eventRepository.delete(event);
        return true;
    }

    public long countEvents() {
        return eventRepository.count();
    }

    public List<EventResponse> getEventActive() {
        boolean isActive = true;
        List<Event> blogList = eventRepository.findByActive(isActive);
        return blogList.stream().map(eventMapper::toResponse).toList();
    }
}
