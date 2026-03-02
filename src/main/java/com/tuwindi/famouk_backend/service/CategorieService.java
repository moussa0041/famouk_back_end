package com.tuwindi.famouk_backend.service;


import com.tuwindi.famouk_backend.dto.mapper.CategorieMapper;
import com.tuwindi.famouk_backend.dto.request.CategorieRequest;
import com.tuwindi.famouk_backend.dto.response.CategorieResponse;
import com.tuwindi.famouk_backend.entity.Categorie;
import com.tuwindi.famouk_backend.entity.enums.TypeCategorie;
import com.tuwindi.famouk_backend.exception.RessourceIntrouvableException;
import com.tuwindi.famouk_backend.repository.CategorieRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class CategorieService {
    private final CategorieRepository repo;
    private final CategorieMapper categorieMapper;


    public CategorieResponse create(CategorieRequest c){
        Categorie categorie = categorieMapper.toEntity(c);

        Categorie catExistant = repo.findByNom(categorie.getNom());

        if(catExistant != null){
            throw new RessourceIntrouvableException("Catégorie existe deja");
        }
        repo.save(categorie);
        return categorieMapper.toResponse(categorie);
    }

    public void update(String id, Categorie updated){
        Categorie c = repo.findById(id).orElseThrow(() -> new RessourceIntrouvableException("Catégorie introuvable"));
        c.setNom(updated.getNom());
        c.setTypeCategorie(updated.getTypeCategorie());
        c.setDescription(updated.getDescription());
        c.setActive(updated.isActive());
         repo.save(c);
    }
    public long countCategories() {
    return repo.count();
}


    public List<CategorieResponse > findAll(){
        List<Categorie> categories = repo.findAll();
        return categories.stream().map(categorieMapper::toResponse).toList();
    }

    public CategorieResponse  findById(String id){
        Categorie categorie = repo.findById(id).orElseThrow(() -> new RessourceIntrouvableException("Catégorie introuvable"));
        return categorieMapper.toResponse(categorie);
    }

    public void deleteCategorie(String id){ repo.deleteById(id); }

    public void deactivate(String id){
        Categorie categorie = repo.findById(id).orElseThrow(() -> new RessourceIntrouvableException("Catégorie introuvable"));
        categorie.setActive(false);
        repo.save(categorie);
    }

    public void activate(String id){
        Categorie categorie = repo.findById(id).orElseThrow(() -> new RessourceIntrouvableException("Catégorie introuvable"));
        categorie.setActive(true);
        repo.save(categorie);
    }

    public List<CategorieResponse > findByType(TypeCategorie type){
        List<Categorie> categories = repo.findByTypeCategorie(type);
        return categories.stream().map(categorieMapper::toResponse).toList();
    }
}