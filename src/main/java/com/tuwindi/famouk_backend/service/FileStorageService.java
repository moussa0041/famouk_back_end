package com.tuwindi.famouk_backend.service;

import com.tuwindi.famouk_backend.config.AppProperties;
import lombok.RequiredArgsConstructor;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class FileStorageService {
    private final AppProperties appProperties;

     public String storeFile(MultipartFile file, String subDirectory) throws IOException {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Fichier invalide ou vide");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.contains(".")) {
            throw new IllegalArgumentException("Nom de fichier invalide");
        }

        String fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
        String uniqueFileName = UUID.randomUUID() + fileExtension;

        Path uploadPath = Paths.get(appProperties.getUploadDir(), subDirectory);

        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        Path filePath = uploadPath.resolve(uniqueFileName);

        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        // On retourne un chemin relatif propre
        return "uploads/" + subDirectory + "/" + uniqueFileName;
    }
    
}
