package com.tuwindi.famouk_backend.service;

import com.tuwindi.famouk_backend.config.AppProperties;
import com.tuwindi.famouk_backend.entity.Ressource;
import com.tuwindi.famouk_backend.repository.RessourceRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RessourceService {
    private final RessourceRepository ressourceRepository;
    private final AppProperties appProperties;

    @Transactional
    public Ressource createRessource(Ressource ressource, MultipartFile imageFile) throws IOException {
        Ressource ressource1 = ressource;

        ressource1.setDatePublication(LocalDate.now());

        if (imageFile != null && !imageFile.isEmpty()) {
            String originalFilename = imageFile.getOriginalFilename();
            String fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
            String uniqueFileName = UUID.randomUUID().toString() + fileExtension;

            // Créer le dossier d’upload si nécessaire
            Path uploadPath = Paths.get(appProperties.getUploadDir() + "/ressource");
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            // Enregistrer le fichier sur le disque
            Path filePath = uploadPath.resolve(uniqueFileName);
            Files.copy(imageFile.getInputStream(), filePath);

            // Enregistrer seulement le chemin relatif dans la BDD
            ressource1.setImageUrl("uploads/ressource/" + uniqueFileName);
        }

        return ressourceRepository.save(ressource1);
    }

    public List<Ressource> getAllRessource(){
        List<Ressource> ressources = ressourceRepository.findAll();
        return ressources;
    }

    public Ressource getById(String id){
        Ressource ressource = ressourceRepository.findById(id).orElseThrow(()-> new EntityNotFoundException("Ressource indisponible"));
        return ressource;
    }

    public void deleteRessource(String id) {
        ressourceRepository.deleteById(id);
    }
}
