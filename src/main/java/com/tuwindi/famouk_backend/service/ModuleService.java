package com.tuwindi.famouk_backend.service;

import com.tuwindi.famouk_backend.entity.Cours;
import com.tuwindi.famouk_backend.entity.Formation;
import com.tuwindi.famouk_backend.entity.Module;
import com.tuwindi.famouk_backend.entity.Quiz;
import com.tuwindi.famouk_backend.exception.ResourceNotFoundException;
import com.tuwindi.famouk_backend.repository.FormationRepository;
import com.tuwindi.famouk_backend.repository.ModuleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ModuleService {

    private final ModuleRepository moduleRepository;
    private final FormationRepository formationRepository;

    /**
     * Crée un nouveau module
     */
    public Module createModule(Long formationId, Module module) {
        log.debug("Création d'un nouveau module pour la formation ID : {}", formationId);
        
        Formation formation = formationRepository.findById(formationId)
                .orElseThrow(() -> new ResourceNotFoundException("Formation non trouvée"));
        
        module.setFormation(formation);
        
        // Si l'ordre n'est pas défini, le mettre à la fin
        if (module.getOrdre() == null) {
            long count = moduleRepository.countByFormationId(formationId);
            module.setOrdre((int) count + 1);
        }
        
        Module savedModule = moduleRepository.save(module);
        log.info("Module créé avec succès : ID {}", savedModule.getId());
        return savedModule;
    }

    /**
     * Récupère un module par ID
     */
    @Transactional(readOnly = true)
    public Module getModuleById(Long id) {
        log.debug("Récupération du module ID : {}", id);
        return moduleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Module non trouvé avec l'ID : " + id));
    }

    /**
     * Récupère tous les modules d'une formation
     */
    @Transactional(readOnly = true)
    public List<Module> getModulesByFormation(Long formationId) {
        log.debug("Récupération des modules de la formation ID : {}", formationId);
        return moduleRepository.findByFormationIdOrderByOrdreAsc(formationId);
    }

    /**
     * Met à jour un module
     */
    public Module updateModule(Long id, Module moduleDetails) {
        log.debug("Mise à jour du module ID : {}", id);
        
        Module module = getModuleById(id);
        
        module.setTitre(moduleDetails.getTitre());
        module.setDescription(moduleDetails.getDescription());
        module.setOrdre(moduleDetails.getOrdre());
        module.setDureeEstimee(moduleDetails.getDureeEstimee());
        
        Module updatedModule = moduleRepository.save(module);
        log.info("Module mis à jour avec succès : ID {}", updatedModule.getId());
        return updatedModule;
    }

    /**
     * Supprime un module
     */
    public void deleteModule(Long id) {
        log.debug("Suppression du module ID : {}", id);
        
        if (!moduleRepository.existsById(id)) {
            throw new ResourceNotFoundException("Module non trouvé avec l'ID : " + id);
        }
        
        moduleRepository.deleteById(id);
        log.info("Module supprimé : ID {}", id);
    }

    /**
     * Ajoute un cours à un module
     */
    public Module ajouterCours(Long moduleId, Cours cours) {
        log.debug("Ajout d'un cours au module ID : {}", moduleId);
        
        Module module = getModuleById(moduleId);
        module.ajouterCours(cours);
        
        Module updatedModule = moduleRepository.save(module);
        log.info("Cours ajouté au module ID : {}", moduleId);
        return updatedModule;
    }

    /**
     * Ajoute un quiz à un module
     */
    public Module ajouterQuiz(Long moduleId, Quiz quiz) {
        log.debug("Ajout d'un quiz au module ID : {}", moduleId);
        
        Module module = getModuleById(moduleId);
        module.setQuiz(quiz);
        
        Module updatedModule = moduleRepository.save(module);
        log.info("Quiz ajouté au module ID : {}", moduleId);
        return updatedModule;
    }

    /**
     * Compte le nombre de modules dans une formation
     */
    @Transactional(readOnly = true)
    public long countModulesByFormation(Long formationId) {
        return moduleRepository.countByFormationId(formationId);
    }

    /**
     * Réorganise l'ordre des modules
     */
    public void reorderModules(Long formationId, List<Long> moduleIds) {
        log.debug("Réorganisation des modules de la formation ID : {}", formationId);
        
        for (int i = 0; i < moduleIds.size(); i++) {
            Module module = getModuleById(moduleIds.get(i));
            module.setOrdre(i + 1);
            moduleRepository.save(module);
        }
        
        log.info("Modules réorganisés pour la formation ID : {}", formationId);
    }

    /**
     * Récupère un module par formation et ordre
     */
    @Transactional(readOnly = true)
    public Module getModuleByFormationAndOrdre(Long formationId, Integer ordre) {
        Module module = moduleRepository.findByFormationIdAndOrdre(formationId, ordre);
        if (module == null) {
            throw new ResourceNotFoundException("Module non trouvé pour la formation " + formationId + " et l'ordre " + ordre);
        }
        return module;
    }
}
