package com.tuwindi.famouk_backend.service;


import com.tuwindi.famouk_backend.config.AppProperties;
import com.tuwindi.famouk_backend.config.WebConfig;
import com.tuwindi.famouk_backend.dto.mapper.FormationMapper;
import com.tuwindi.famouk_backend.dto.request.FormationRequest;
import com.tuwindi.famouk_backend.entity.Formation;
import com.tuwindi.famouk_backend.entity.Module;
import com.tuwindi.famouk_backend.exception.ResourceNotFoundException;
import com.tuwindi.famouk_backend.repository.FormationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class FormationService {

    private final FormationRepository formationRepository;
    private final FormationMapper formationMapper;
    private final AppProperties appProperties;

    @Transactional
    public Formation createFormation(FormationRequest formationRequest, MultipartFile imageFile) throws IOException {

        Formation formation =formationMapper.toEntity(formationRequest);

        log.debug("Création d'une nouvelle formation : {}", formation.getTitre());

        if (imageFile != null && !imageFile.isEmpty()) {
            String originalFilename = imageFile.getOriginalFilename();
            String fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
            String uniqueFileName = UUID.randomUUID().toString() + fileExtension;

            // Créer le dossier d’upload si nécessaire
            Path uploadPath = Paths.get(appProperties.getUploadDir() + "/formation");
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            // Enregistrer le fichier sur le disque
            Path filePath = uploadPath.resolve(uniqueFileName);
            Files.copy(imageFile.getInputStream(), filePath);

            // Enregistrer seulement le chemin relatif dans la BDD
            formation.setImageUrl("uploads/formation/" + uniqueFileName);
        }
        Formation savedFormation = formationRepository.save(formation);

        log.info("Formation créée avec succès : ID {}", savedFormation.getId());
        return savedFormation;
    }

    @Transactional(readOnly = true)
    public Formation getFormationById(Long id) {
        log.debug("Récupération de la formation ID : {}", id);
        return formationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Formation non trouvée avec l'ID : " + id));
    }

    @Transactional(readOnly = true)
    public List<Formation> getAllActiveFormations() {
        log.debug("Récupération de toutes les formations actives");
        return formationRepository.findByActiveTrue();
    }

    @Transactional(readOnly = true)
    public List<Formation> getAllFormations() {
        log.debug("Récupération de toutes les formations");
        return formationRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Formation> getFormationsByCategorie(String categorie) {
        log.debug("Recherche de formations par catégorie : {}", categorie);
        return formationRepository.findByCategorieAndActiveTrue(categorie);
    }

    @Transactional(readOnly = true)
    public List<Formation> getFormationsByNiveau(String niveau) {
        log.debug("Recherche de formations par niveau : {}", niveau);
        return formationRepository.findByNiveauAndActiveTrue(niveau);
    }

    @Transactional(readOnly = true)
    public List<Formation> searchFormations(String keyword) {
        log.debug("Recherche de formations avec le mot-clé : {}", keyword);
        return formationRepository.searchActiveByKeyword(keyword);
    }

    @Transactional(readOnly = true)
    public List<Formation> searchFormationsWithFilters(String categorie, String niveau, Integer maxDuree) {
        log.debug("Recherche avancée : catégorie={}, niveau={}, maxDuree={}", categorie, niveau, maxDuree);
        return formationRepository.searchWithFilters(categorie, niveau, maxDuree);
    }

    @Transactional(readOnly = true)
    public List<String> getAllCategories() {
        return formationRepository.findAllCategories();
    }

    @Transactional(readOnly = true)
    public List<String> getAllNiveaux() {
        return formationRepository.findAllNiveaux();
    }

    @Transactional(readOnly = true)
    public List<Formation> getMostPopularFormations() {
        log.debug("Récupération des formations les plus populaires");
        return formationRepository.findMostPopular();
    }

    @Transactional(readOnly = true)
    public List<Formation> getRecentFormations() {
        log.debug("Récupération des formations récentes");
        return formationRepository.findTop10ByActiveTrueOrderByDateCreationDesc();
    }

    public Formation updateFormation(Long id, Formation formationDetails) {
        log.debug("Mise à jour de la formation ID : {}", id);
        
        Formation formation = getFormationById(id);
        
        formation.setTitre(formationDetails.getTitre());
        formation.setDescription(formationDetails.getDescription());
        formation.setImageUrl(formationDetails.getImageUrl());
        formation.setCategorie(formationDetails.getCategorie());
        formation.setDureeEstimee(formationDetails.getDureeEstimee());
        formation.setNiveau(formationDetails.getNiveau());

        Formation updatedFormation = formationRepository.save(formation);
        log.info("Formation mise à jour avec succès : ID {}", updatedFormation.getId());
        return updatedFormation;
    }


    public void publishFormation(Long id) {
        log.debug("Publication de la formation ID : {}", id);
        
        Formation formation = getFormationById(id);
        formation.setActive(true);
        formationRepository.save(formation);
        
        log.info("Formation publiée : ID {}", id);
    }

    /**
     * Dépublie une formation (la rend inactive)
     */
    public void unpublishFormation(Long id) {
        log.debug("Dépublication de la formation ID : {}", id);
        
        Formation formation = getFormationById(id);
        formation.setActive(false);
        formationRepository.save(formation);
        
        log.info("Formation dépubliée : ID {}", id);
    }

    /**
     * Supprime une formation
     */
    public void deleteFormation(Long id) {
        log.debug("Suppression de la formation ID : {}", id);
        
        if (!formationRepository.existsById(id)) {
            throw new ResourceNotFoundException("Formation non trouvée avec l'ID : " + id);
        }
        
        formationRepository.deleteById(id);
        log.info("Formation supprimée : ID {}", id);
    }

    /**
     * Ajoute un module à une formation
     */
    public Formation ajouterModule(Long formationId, Module module) {
        log.debug("Ajout d'un module à la formation ID : {}", formationId);
        
        Formation formation = getFormationById(formationId);
        formation.ajouterModule(module);
        
        Formation updatedFormation = formationRepository.save(formation);
        log.info("Module ajouté à la formation ID : {}", formationId);
        return updatedFormation;
    }

    /**
     * Compte le nombre de formations actives
     */
    @Transactional(readOnly = true)
    public long countActiveFormations() {
        return formationRepository.countByActiveTrue();
    }


}
