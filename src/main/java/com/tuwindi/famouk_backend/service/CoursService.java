package com.tuwindi.famouk_backend.service;



import com.tuwindi.famouk_backend.dto.mapper.CourMapper;
import com.tuwindi.famouk_backend.dto.request.CoursRequestDTO;
import com.tuwindi.famouk_backend.dto.response.CoursResponseDTO;
import com.tuwindi.famouk_backend.entity.Cours;
import com.tuwindi.famouk_backend.entity.Module;
import com.tuwindi.famouk_backend.entity.enums.TypeContenu;
import com.tuwindi.famouk_backend.exception.ResourceNotFoundException;
import com.tuwindi.famouk_backend.repository.CoursRepository;
import com.tuwindi.famouk_backend.repository.ModuleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CoursService {

    private final CoursRepository coursRepository;
    private final ModuleRepository moduleRepository;
    private final FileStorageService fileStorageService;
    private final CourMapper courMapper;

    public CoursResponseDTO createCours(Long moduleId, CoursRequestDTO cour, MultipartFile fichier) throws IOException {
        log.debug("Création d'un nouveau cours pour le module ID : {}", moduleId);
        
        Module module = moduleRepository.findById(moduleId)
                .orElseThrow(() -> new ResourceNotFoundException("Module non trouvé"));

        Cours cours = courMapper.toEntity(cour);
        
        cours.setModule(module);

        if (cours.getOrdre() == null) {
            long count = coursRepository.countByModuleId(moduleId);
            cours.setOrdre((int) count + 1);
        }

        boolean hasFile = (fichier != null && !fichier.isEmpty());

        log.debug("Type reçu: {}", cours.getTypeContenu());
        log.debug("VideoUrl reçu: '{}'", cours.getVideoUrl());
        log.debug("DocumentUrl reçu: '{}'", cours.getDocumentUrl());
        log.debug("Fichier null ? {}", fichier == null);

        switch (cours.getTypeContenu()){
            case VIDEO :
                if (!hasFile && (cours.getVideoUrl() == null || cours.getVideoUrl().isBlank())) {
                    throw new IllegalArgumentException(
                            "Vous devez fournir soit un fichier vidéo soit un lien vidéo");
                }

                if (hasFile) {
                    String videoPath = fileStorageService.storeFile(fichier, "cours/videos");
                    cours.setVideoUrl(videoPath);
                }

                cours.setDocumentUrl(null);
                break;

            case PDF:
            case PRESENTATION:
                if (!hasFile && (cours.getDocumentUrl() == null || cours.getDocumentUrl().isBlank())) {
                    throw new IllegalArgumentException(
                            "Vous devez fournir soit un fichier document soit un lien");
                }

                if (hasFile) {
                    String docPath = fileStorageService.storeFile(fichier, "cours/documents");
                    cours.setDocumentUrl(docPath);
                }

                cours.setVideoUrl(null);
                break;

            case TEXTE:
                if (cours.getContenu() == null || cours.getContenu().isBlank()){
                    throw new IllegalArgumentException("Le contenu texte est obligatoire");
                }
                cours.setVideoUrl(null);
                cours.setDocumentUrl(null);
                break;

            default:
                throw new IllegalStateException("Type de contenu non supporté");
        }
        
        Cours savedCours = coursRepository.save(cours);
        log.info("Cours créé avec succès : ID {}", savedCours.getId());
        return courMapper.toResponse(savedCours);
    }

    /**
     * Récupère un cours par ID
     */
    @Transactional(readOnly = true)
    public Cours getCoursById(Long id) {
        log.debug("Récupération du cours ID : {}", id);
        return coursRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cours non trouvé avec l'ID : " + id));
    }

    /**
     * Récupère tous les cours d'un module
     */
    @Transactional(readOnly = true)
    public List<Cours> getCoursByModule(Long moduleId) {
        log.debug("Récupération des cours du module ID : {}", moduleId);
        return coursRepository.findByModuleIdOrderByOrdreAsc(moduleId);
    }

    /**
     * Récupère les cours par type de contenu
     */
    @Transactional(readOnly = true)
    public List<Cours> getCoursByTypeContenu(TypeContenu typeContenu) {
        log.debug("Récupération des cours de type : {}", typeContenu);
        return coursRepository.findByTypeContenu(typeContenu);
    }

    /**
     * Récupère les cours d'un module par type
     */
    @Transactional(readOnly = true)
    public List<Cours> getCoursByModuleAndType(Long moduleId, TypeContenu typeContenu) {
        log.debug("Récupération des cours du module {} de type {}", moduleId, typeContenu);
        return coursRepository.findByModuleIdAndTypeContenu(moduleId, typeContenu);
    }

    /**
     * Met à jour un cours
     */
    public Cours updateCours(Long id, Cours coursDetails) {
        log.debug("Mise à jour du cours ID : {}", id);
        
        Cours cours = getCoursById(id);
        
        cours.setTitre(coursDetails.getTitre());
        cours.setContenu(coursDetails.getContenu());
        cours.setTypeContenu(coursDetails.getTypeContenu());
        cours.setVideoUrl(coursDetails.getVideoUrl());
        cours.setDocumentUrl(coursDetails.getDocumentUrl());
        cours.setOrdre(coursDetails.getOrdre());
        
        Cours updatedCours = coursRepository.save(cours);
        log.info("Cours mis à jour avec succès : ID {}", updatedCours.getId());
        return updatedCours;
    }

    /**
     * Supprime un cours
     */
    public void deleteCours(Long id) {
        log.debug("Suppression du cours ID : {}", id);
        
        if (!coursRepository.existsById(id)) {
            throw new ResourceNotFoundException("Cours non trouvé avec l'ID : " + id);
        }
        
        coursRepository.deleteById(id);
        log.info("Cours supprimé : ID {}", id);
    }

    /**
     * Compte le nombre de cours dans un module
     */
    @Transactional(readOnly = true)
    public long countCoursByModule(Long moduleId) {
        return coursRepository.countByModuleId(moduleId);
    }

    /**
     * Réorganise l'ordre des cours
     */
    public void reorderCours(Long moduleId, List<Long> coursIds) {
        log.debug("Réorganisation des cours du module ID : {}", moduleId);
        
        for (int i = 0; i < coursIds.size(); i++) {
            Cours cours = getCoursById(coursIds.get(i));
            cours.setOrdre(i + 1);
            coursRepository.save(cours);
        }
        
        log.info("Cours réorganisés pour le module ID : {}", moduleId);
    }

    /**
     * Upload d'une vidéo (URL)
     */
    public Cours uploadVideo(Long coursId, String videoUrl) {
        log.debug("Upload de vidéo pour le cours ID : {}", coursId);
        
        Cours cours = getCoursById(coursId);
        cours.setVideoUrl(videoUrl);
        cours.setTypeContenu(TypeContenu.VIDEO);
        
        Cours updatedCours = coursRepository.save(cours);
        log.info("Vidéo uploadée pour le cours ID : {}", coursId);
        return updatedCours;
    }

    /**
     * Upload d'un document (URL)
     */
    public Cours uploadDocument(Long coursId, String documentUrl, TypeContenu typeContenu) {
        log.debug("Upload de document pour le cours ID : {}", coursId);
        
        Cours cours = getCoursById(coursId);
        cours.setDocumentUrl(documentUrl);
        cours.setTypeContenu(typeContenu);
        
        Cours updatedCours = coursRepository.save(cours);
        log.info("Document uploadé pour le cours ID : {}", coursId);
        return updatedCours;
    }
}
