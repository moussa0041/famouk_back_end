package com.tuwindi.famouk_backend.service;

import com.tuwindi.famouk_backend.config.AppProperties;
import com.tuwindi.famouk_backend.entity.HeadImage;
import com.tuwindi.famouk_backend.exception.RessourceIntrouvableException;
import com.tuwindi.famouk_backend.repository.HeadImageRepository;
import com.tuwindi.famouk_backend.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class HeadImageService {

    private final HeadImageRepository repo;
    private UtilisateurRepository userRepo;
    private final AppProperties appProperties;

    // CREATE
    public void create(String pageName, String description, MultipartFile imageFile, String ajouterPar) throws Exception {
        HeadImage headImage = new HeadImage();
        headImage.setPageName(pageName);
        headImage.setDescription(description);
       headImage.setAjouterPar(ajouterPar);
        // Sauvegarde de l'image
    if (imageFile != null && !imageFile.isEmpty()) {
        String imagePath = saveImage(imageFile);
        headImage.setImage(imagePath);
    }

        repo.save(headImage);
    }

       public List<HeadImage> getAll() {
        return repo.findAll();
    }

    // READ par page
    public HeadImage getByPageName(String pageName) throws RessourceIntrouvableException {
        return repo.findByPageName(pageName)
                .orElseThrow(() -> new RessourceIntrouvableException("Image pour la page " + pageName + " introuvable."));
    }

    public long countHeadImages() {
    return repo.count();
}


    // UPDATE
    public void update(String idHeadImage, String pageName, String description, MultipartFile imageFile,String modifierPar) throws Exception {
        HeadImage existing = repo.findById(idHeadImage)
                .orElseThrow(() -> new RessourceIntrouvableException("Image d'en-tête non trouvée."));
          existing.setModifierPar(modifierPar);
              if (pageName != null) existing.setPageName(pageName);
        if (description != null) existing.setDescription(description);

        if (imageFile != null && !imageFile.isEmpty()) {
             // delete ancienne image
        if (existing.getImage() != null) {
            Path oldImagePath = Paths.get(appProperties.getUploadDir(), existing.getImage().replace("uploads/", ""));
            Files.deleteIfExists(oldImagePath);
        }
        
        // Enregistrer la nouvelle
        String newPath = saveImage(imageFile);
        existing.setImage(newPath);
    }

        repo.save(existing);
    }

    // DELETE
    public void delete(String idHeadImage) throws Exception {
        HeadImage existing = repo.findById(idHeadImage)
                .orElseThrow(() -> new RessourceIntrouvableException("Image d'en-tête non trouvée."));
        repo.delete(existing);
    }

    // Sauvegarde fichier image sur disque
    private String saveImage(MultipartFile imageFile) throws IOException {
    if (imageFile == null || imageFile.isEmpty()) {
        return null;
    }

    String originalFilename = imageFile.getOriginalFilename();
    String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
    String uniqueName = UUID.randomUUID().toString() + extension;

    // ✅ Chemin final du dossier event_images
    Path uploadPath = Paths.get(appProperties.getUploadDir() + "/head_images");

    if (!Files.exists(uploadPath)) {
        Files.createDirectories(uploadPath);
    }

    Path filePath = uploadPath.resolve(uniqueName);
    Files.copy(imageFile.getInputStream(), filePath);

    // ✅ IMPORTANT : stocker RELATIF comme Blog
    return "uploads/head_images/" + uniqueName;
}


}
